package com.flownode.backend.core.execution.coordination;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.coordination.tracking.ScheduledNodeTracker;
import com.flownode.backend.core.state.NodeState;
import com.flownode.backend.core.workflow.Edge;
import com.flownode.backend.core.workflow.Workflow;

/**
 * Propagates SKIPPED state through workflow branches excluded from execution.
 *
 * <p>A node is marked SKIPPED only when ALL of the following hold:
 * <ol>
 *     <li>Every parent node has reached a terminal state (COMPLETED, FAILED, SKIPPED).</li>
 *     <li>The node was never scheduled for execution on the active path.</li>
 * </ol>
 *
 * <p>Fix 3 — concurrent safety of allParentsTerminal + setNodeState:
 * In the concurrent executor, two node threads on opposite skipped branches
 * can both call propagateSkip() simultaneously. Both may pass
 * allParentsTerminal() and both call setNodeState(SKIPPED) on the same
 * convergence join node. ConcurrentHashMap makes the write itself safe,
 * but the check-then-act sequence is not atomic.
 *
 * <p>Fix: the check and the state transition are wrapped in a synchronized
 * block keyed on the node's interned String. This ensures only one thread
 * can evaluate + transition a given node at a time, while threads working
 * on different nodes do not block each other (String.intern() gives a
 * unique monitor per nodeId).
 *
 * @since 3.1
 */
public class SkipPropagator {

    private final ScheduledNodeTracker scheduledNodeTracker;

    public SkipPropagator(ScheduledNodeTracker scheduledNodeTracker) {
        this.scheduledNodeTracker = scheduledNodeTracker;
    }

    /**
     * Propagates SKIPPED state starting from seedNodeId using an
     * iterative BFS worklist.
     *
     * @param seedNodeId first node on the non-taken branch
     * @param workflow   workflow definition
     * @param context    execution context holding per-node states
     */
    public void propagateSkip(
            String seedNodeId,
            Workflow workflow,
            WorkflowExecutionContext context) {

        SkipWorklist worklist = new SkipWorklist();
        worklist.seed(seedNodeId);

        while (!worklist.isEmpty()) {

            String nodeId = worklist.poll();

            // FIX 3: synchronize on interned nodeId so concurrent SkipPropagator
            // instances running on different threads cannot simultaneously evaluate
            // and transition the same convergence join node.
            synchronized (nodeId.intern()) {

                // Already SKIPPED — just propagate to children
                if (context.getNodeState(nodeId) == NodeState.SKIPPED) {
                    enqueueChildren(nodeId, workflow, worklist);
                    continue;
                }

                // Active execution path — never override to SKIPPED
                if (scheduledNodeTracker.isScheduled(nodeId)) {
                    continue;
                }

                // Join gate: all parents must be terminal before we skip this node.
                // If any parent is still pending, it will eventually become SKIPPED
                // and re-enqueue this node via enqueueChildren().
                if (!allParentsTerminal(nodeId, workflow, context)) {
                    continue;
                }

                context.setNodeState(nodeId, NodeState.SKIPPED);

            } // end synchronized — release lock before enqueuing children

            enqueueChildren(nodeId, workflow, worklist);
        }
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private boolean allParentsTerminal(
            String nodeId,
            Workflow workflow,
            WorkflowExecutionContext context) {

        for (String parentId : workflow.getParentNodeIds(nodeId)) {
            if (!isTerminal(context.getNodeState(parentId))) {
                return false;
            }
        }
        return true;
    }

    private boolean isTerminal(NodeState state) {
        return state == NodeState.COMPLETED
                || state == NodeState.FAILED
                || state == NodeState.SKIPPED;
    }

    private void enqueueChildren(
            String nodeId,
            Workflow workflow,
            SkipWorklist worklist) {

        for (Edge edge : workflow.getOutgoingEdges(nodeId)) {
            worklist.enqueue(edge.getTargetNodeId());
        }
    }
}