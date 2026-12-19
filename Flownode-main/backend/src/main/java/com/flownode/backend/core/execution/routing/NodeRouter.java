package com.flownode.backend.core.execution.routing;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.coordination.JoinReadinessEvaluator;
import com.flownode.backend.core.execution.coordination.SkipPropagator;
import com.flownode.backend.core.execution.coordination.tracking.ScheduledNodeTracker;
import com.flownode.backend.core.execution.node.Node;
import com.flownode.backend.core.workflow.Edge;
import com.flownode.backend.core.workflow.TransitionType;
import com.flownode.backend.core.workflow.Workflow;

import java.util.Queue;

/**
 * Routes workflow execution after a node has successfully completed.
 *
 * <p>Updated in 3.1 for concurrent safety:
 * <ul>
 *     <li>{@code scheduleChildNode} now uses the atomic
 *         {@link ScheduledNodeTracker#markScheduled} which returns
 *         {@code true} only for the first caller — eliminating the
 *         check-then-act race condition that existed when
 *         {@code isScheduled()} and {@code markScheduled()} were
 *         two separate calls.</li>
 *     <li>The {@code readyQueue} parameter is a {@link Queue} —
 *         callers pass a {@link java.util.concurrent.BlockingQueue}
 *         at runtime, whose {@code offer()} is thread-safe.</li>
 * </ul>
 *
 * @since 3.1
 */
public class NodeRouter {

    private final JoinReadinessEvaluator joinReadinessEvaluator;

    public NodeRouter(JoinReadinessEvaluator joinReadinessEvaluator) {
        this.joinReadinessEvaluator = joinReadinessEvaluator;
    }

    /**
     * Routes execution from the specified node.
     *
     * @param currentNode          completed node
     * @param workflow             workflow definition
     * @param context              workflow execution context
     * @param scheduledNodeTracker scheduled node tracker for this run
     * @param readyQueue           execution queue (thread-safe BlockingQueue at runtime)
     */
    public void route(
            Node currentNode,
            Workflow workflow,
            WorkflowExecutionContext context,
            ScheduledNodeTracker scheduledNodeTracker,
            Queue<String> readyQueue) {

        switch (currentNode.getNodeType()) {

            case CONDITION:
                routeCondition(currentNode, workflow, context, scheduledNodeTracker, readyQueue);
                break;

            default:
                routeNormal(currentNode, workflow, context, scheduledNodeTracker, readyQueue);
        }
    }

    // ----------------------------------------------------------------
    // Normal routing
    // ----------------------------------------------------------------

    private void routeNormal(
            Node currentNode,
            Workflow workflow,
            WorkflowExecutionContext context,
            ScheduledNodeTracker scheduledNodeTracker,
            Queue<String> readyQueue) {

        for (Edge edge : workflow.getOutgoingEdges(currentNode.getNodeId())) {

            if (edge.getTransitionType() != TransitionType.NORMAL) {
                continue;
            }

            scheduleChildNode(edge.getTargetNodeId(), workflow, context, scheduledNodeTracker, readyQueue);
        }
    }

    // ----------------------------------------------------------------
    // Condition routing
    // ----------------------------------------------------------------

    private void routeCondition(
            Node currentNode,
            Workflow workflow,
            WorkflowExecutionContext context,
            ScheduledNodeTracker scheduledNodeTracker,
            Queue<String> readyQueue) {

        // Fresh propagator bound to this run's tracker
        SkipPropagator skipPropagator = new SkipPropagator(scheduledNodeTracker);

        boolean decision = context.getConditionResult(currentNode.getNodeId());

        for (Edge edge : workflow.getOutgoingEdges(currentNode.getNodeId())) {

            boolean shouldFollow =
                    (decision  && edge.getTransitionType() == TransitionType.CONDITION_TRUE)
                            || (!decision && edge.getTransitionType() == TransitionType.CONDITION_FALSE);

            if (!shouldFollow) {
                skipPropagator.propagateSkip(edge.getTargetNodeId(), workflow, context);
                continue;
            }

            scheduleChildNode(edge.getTargetNodeId(), workflow, context, scheduledNodeTracker, readyQueue);
        }
    }

    // ----------------------------------------------------------------
    // Schedule helper — atomic, race-condition-free
    // ----------------------------------------------------------------

    /**
     * Schedules a child node for execution if:
     * <ol>
     *     <li>All its parents have resolved (join gate).</li>
     *     <li>It has not already been scheduled (duplicate prevention).</li>
     * </ol>
     *
     * <p>The duplicate check uses {@link ScheduledNodeTracker#markScheduled}
     * which atomically adds and returns {@code true} only for the winning
     * thread. This replaces the old two-step {@code isScheduled()} /
     * {@code markScheduled()} pattern which had a TOCTOU race under
     * concurrent execution.
     */
    private void scheduleChildNode(
            String childNodeId,
            Workflow workflow,
            WorkflowExecutionContext context,
            ScheduledNodeTracker scheduledNodeTracker,
            Queue<String> readyQueue) {

        if (!joinReadinessEvaluator.isReady(childNodeId, workflow, context)) {
            return;
        }

        // Atomic: only the first thread to win markScheduled() enqueues the node
        if (scheduledNodeTracker.markScheduled(childNodeId)) {
            readyQueue.offer(childNodeId);
        }
    }
}