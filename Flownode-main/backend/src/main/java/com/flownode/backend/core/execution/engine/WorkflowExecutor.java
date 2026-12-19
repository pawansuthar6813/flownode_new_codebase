package com.flownode.backend.core.execution.engine;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.coordination.FailurePropagator;
import com.flownode.backend.core.execution.coordination.JoinReadinessEvaluator;
import com.flownode.backend.core.execution.coordination.tracking.ExecutionTracker;
import com.flownode.backend.core.execution.coordination.tracking.ScheduledNodeTracker;
import com.flownode.backend.core.execution.node.Node;
import com.flownode.backend.core.execution.routing.NodeRouter;
import com.flownode.backend.core.state.NodeState;
import com.flownode.backend.core.state.WorkflowState;
import com.flownode.backend.core.workflow.Workflow;
import com.flownode.backend.core.workflow.validation.WorkflowValidator;

import java.util.LinkedList;
import java.util.Queue;

public class WorkflowExecutor {
    private final RetryExecutor retryExecutor;
    private final WorkflowValidator workflowValidator;
    private final NodeRouter nodeRouter;
    private final FailurePropagator failurePropagator;

    public WorkflowExecutor() {
        this(
                new RetryExecutor(new NodeExecutor()),
                new WorkflowValidator(),
                new NodeRouter(new JoinReadinessEvaluator())
        );
    }

    public WorkflowExecutor(RetryExecutor retryExecutor, WorkflowValidator workflowValidator, NodeRouter nodeRouter) {
        this.retryExecutor = retryExecutor;
        this.workflowValidator = workflowValidator;
        this.nodeRouter = nodeRouter;
        this.failurePropagator = new FailurePropagator();
    }

    public WorkflowExecutionContext execute(Workflow workflow) {
        workflowValidator.validate(workflow);
        WorkflowExecutionContext context = new WorkflowExecutionContext(workflow.getWorkflowId());
        ExecutionTracker executionTracker = new ExecutionTracker();
        ScheduledNodeTracker scheduledNodeTracker = new ScheduledNodeTracker();
        Queue<String> readyQueue = new LinkedList<>();

        scheduledNodeTracker.markScheduled(workflow.getStartNodeId());
        readyQueue.offer(workflow.getStartNodeId());

        runInternal(workflow, context, executionTracker, scheduledNodeTracker, readyQueue);
        return context;
    }

    private void runInternal(Workflow workflow, WorkflowExecutionContext context, ExecutionTracker executionTracker,
                             ScheduledNodeTracker scheduledNodeTracker, Queue<String> readyQueue) {

        workflow.setWorkflowState(WorkflowState.RUNNING);

        boolean hasFailures = false;
        Throwable terminalException = null;

        while (!readyQueue.isEmpty()) {
            if (context.isCancelled()) break;

            String currentNodeId = readyQueue.poll();
            if (!executionTracker.markExecuted(currentNodeId)) continue;

            Node currentNode = workflow.getNode(currentNodeId)
                    .orElseThrow(() -> new IllegalArgumentException("Node not found: " + currentNodeId));

            try {
                retryExecutor.executeNode(currentNode, context);
                nodeRouter.route(currentNode, workflow, context, scheduledNodeTracker, readyQueue);
            } catch (Exception e) {
                context.setNodeState(currentNodeId, NodeState.FAILED);
                hasFailures = true;
                terminalException = e;

                if (workflow.getFailurePolicy() == WorkflowFailurePolicy.FAIL_FAST
                        || workflow.getFailurePolicy() == WorkflowFailurePolicy.COMPENSATE_ON_FAILURE) {
                    context.cancel();
                    workflow.setWorkflowState(WorkflowState.FAILED);
                    break;
                } else if (workflow.getFailurePolicy() == WorkflowFailurePolicy.CONTINUE_ON_FAILURE) {
                    failurePropagator.propagateFailure(currentNodeId, workflow, context);
                }
            }
        }

        if (!context.isCancelled()) {
            workflow.setWorkflowState(hasFailures ? WorkflowState.FAILED : WorkflowState.COMPLETED);
        }

        if (terminalException != null && workflow.getFailurePolicy() != WorkflowFailurePolicy.CONTINUE_ON_FAILURE) {
            throw new RuntimeException("Workflow failed at terminal node", terminalException);
        }
    }
}