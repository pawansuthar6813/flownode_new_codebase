package com.flownode.backend.core.execution.node.impl.lifecycle;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;

public class StartNode extends BaseNode {

    public StartNode(String nodeId){
        super("START_NODE", nodeId, NodeType.START);
    }

    @Override
    protected void process(WorkflowExecutionContext context) {
        System.out.println("Workflow Started with id : " + context.getWorkflowId());
    }

    @Override
    public NodeType getNodeType() {
        return nodeType;
    }
}
