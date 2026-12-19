package com.flownode.backend.core.execution.engine;

import com.flownode.backend.core.execution.config.TimeoutConfig;
import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.coordination.FailurePropagator;
import com.flownode.backend.core.execution.coordination.tracking.ExecutionTracker;
import com.flownode.backend.core.execution.coordination.tracking.ScheduledNodeTracker;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.Node;
import com.flownode.backend.core.execution.routing.NodeRouter;
import com.flownode.backend.core.state.NodeState;
import com.flownode.backend.core.state.WorkflowState;
import com.flownode.backend.core.workflow.Workflow;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class ConcurrentNodeExecutor {
    private final RetryExecutor retryExecutor;
    private final NodeRouter nodeRouter;
    private final ExecutorService nodeThreadPool;
    private final FailurePropagator failurePropagator;

    public ConcurrentNodeExecutor(NodeExecutor nodeExecutor, NodeRouter nodeRouter, int parallelism) {
        this.retryExecutor = new RetryExecutor(nodeExecutor);
        this.nodeRouter = nodeRouter;
        this.nodeThreadPool = Executors.newFixedThreadPool(parallelism);
        this.failurePropagator = new FailurePropagator();
    }

    public WorkflowExecutionContext execute(Workflow workflow, EngineServices engineServices) {
        WorkflowExecutionContext context = new WorkflowExecutionContext(workflow.getWorkflowId());
        context.setEngineServices(engineServices);
        ExecutionTracker executionTracker = new ExecutionTracker();
        ScheduledNodeTracker scheduledTracker = new ScheduledNodeTracker();
        BlockingQueue<String> readyQueue = new LinkedBlockingQueue<>();

        scheduledTracker.markScheduled(workflow.getStartNodeId());
        readyQueue.offer(workflow.getStartNodeId());

        runInternal(workflow, context, executionTracker, scheduledTracker, readyQueue);
        return context;
    }

    private void runInternal(Workflow workflow, WorkflowExecutionContext context, ExecutionTracker executionTracker,
                             ScheduledNodeTracker scheduledTracker, BlockingQueue<String> readyQueue) {
        workflow.setWorkflowState(WorkflowState.RUNNING);

        BlockingQueue<Object> completionSignal = new LinkedBlockingQueue<>();
        final Object SIGNAL = new Object();

        AtomicInteger inFlight = new AtomicInteger(0);
        AtomicReference<Throwable> firstFailure = new AtomicReference<>(null);

        while (true) {
            if (context.isCancelled()) break;

            String nodeId;
            while ((nodeId = readyQueue.poll()) != null) {
                if (firstFailure.get() != null && workflow.getFailurePolicy() != WorkflowFailurePolicy.CONTINUE_ON_FAILURE) {
                    break;
                }

                if (!executionTracker.markExecuted(nodeId)) continue;

                final String capturedId = nodeId;
                final Node capturedNode = workflow.getNode(capturedId)
                        .orElseThrow(() -> new IllegalArgumentException("Node not found: " + capturedId));

                inFlight.incrementAndGet();

                nodeThreadPool.submit(() -> {
                    try {
                        if (context.isCancelled()) return null;

                        if (capturedNode instanceof BaseNode && ((BaseNode) capturedNode).getTimeoutConfig() != null) {
                            TimeoutConfig tc = ((BaseNode) capturedNode).getTimeoutConfig();
                            Future<?> future = Executors.newSingleThreadExecutor().submit(() -> {
                                retryExecutor.executeNode(capturedNode, context);
                            });
                            try {
                                future.get(tc.getDuration(), tc.getUnit());
                            } catch (TimeoutException te) {
                                future.cancel(true);
                                throw new RuntimeException("Node timed out: " + capturedId);
                            }
                        } else {
                            retryExecutor.executeNode(capturedNode, context);
                        }

                        if (firstFailure.get() == null || workflow.getFailurePolicy() == WorkflowFailurePolicy.CONTINUE_ON_FAILURE) {
                            nodeRouter.route(capturedNode, workflow, context, scheduledTracker, readyQueue);
                        }
                    } catch (Throwable e) {
                        context.setNodeState(capturedId, NodeState.FAILED);
                        firstFailure.compareAndSet(null, e);

                        if (workflow.getFailurePolicy() == WorkflowFailurePolicy.FAIL_FAST ||
                                workflow.getFailurePolicy() == WorkflowFailurePolicy.COMPENSATE_ON_FAILURE) {
                            context.cancel();
                        } else if (workflow.getFailurePolicy() == WorkflowFailurePolicy.CONTINUE_ON_FAILURE) {
                            failurePropagator.propagateFailure(capturedId, workflow, context);
                        }
                    } finally {
                        inFlight.decrementAndGet();
                        completionSignal.offer(SIGNAL);
                    }
                    return null;
                });
            }

            if (inFlight.get() == 0 && readyQueue.isEmpty()) break;

            try {
                completionSignal.poll(100, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        Throwable failure = firstFailure.get();
        if (failure != null) {
            workflow.setWorkflowState(WorkflowState.FAILED);
            if (failure instanceof RuntimeException) throw (RuntimeException) failure;
            throw new RuntimeException("Workflow execution failed", failure);
        } else if (context.isCancelled()) {
            workflow.setWorkflowState(WorkflowState.FAILED);
        } else {
            workflow.setWorkflowState(WorkflowState.COMPLETED);
        }
    }

    public void shutdown() {
        nodeThreadPool.shutdown();
        try {
            if (!nodeThreadPool.awaitTermination(60, TimeUnit.SECONDS)) nodeThreadPool.shutdownNow();
        } catch (InterruptedException e) {
            nodeThreadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}