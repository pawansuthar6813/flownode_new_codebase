package com.flownode.backend.core.execution.coordination;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.state.NodeState;
import com.flownode.backend.core.workflow.Edge;
import com.flownode.backend.core.workflow.Workflow;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Cascades FAILED state downstream when a workflow uses CONTINUE_ON_FAILURE policy.
 */
public class FailurePropagator {

    public void propagateFailure(String seedNodeId, Workflow workflow, WorkflowExecutionContext context) {
        Queue<String> queue = new LinkedList<>();
        queue.offer(seedNodeId);

        while (!queue.isEmpty()) {
            String nodeId = queue.poll();

            synchronized (nodeId.intern()) {
                if (context.getNodeState(nodeId) == NodeState.FAILED) {
                    continue;
                }
                context.setNodeState(nodeId, NodeState.FAILED);
            }

            for (Edge edge : workflow.getOutgoingEdges(nodeId)) {
                queue.offer(edge.getTargetNodeId());
            }
        }
    }
}