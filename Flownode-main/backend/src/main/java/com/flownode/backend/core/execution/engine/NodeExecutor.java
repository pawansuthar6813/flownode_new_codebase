package com.flownode.backend.core.execution.engine;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.Node;
import com.flownode.backend.core.state.NodeState;

public class NodeExecutor {

    public void executeNode(Node node, WorkflowExecutionContext context) {
        if (context.isCancelled()) {
            return;
        }

        String nodeId = node.getNodeId();

        context.setNodeState(nodeId, NodeState.READY);
        context.setNodeState(nodeId, NodeState.RUNNING);

        node.execute(context);

        if (!context.isCancelled()) {
            context.setNodeState(nodeId, NodeState.COMPLETED);
        }
    }
}