package com.flownode.backend.core.execution.node.impl.task;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;

public abstract class TaskNode extends BaseNode {

    public TaskNode(String nodeName, String nodeId) {
        super(nodeName, nodeId, NodeType.TASK);
    }

    @Override
    public NodeType getNodeType() {
        return nodeType;
    }
}
