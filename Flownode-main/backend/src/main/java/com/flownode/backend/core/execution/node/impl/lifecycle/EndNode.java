package com.flownode.backend.core.execution.node.impl.lifecycle;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;

public class EndNode extends BaseNode {

    public EndNode(String nodeName){
        super("END_NODE", nodeName, NodeType.END);
    }

    @Override
    protected void process(WorkflowExecutionContext context) {
        System.out.println("Workflow is stopped with id : " + context.getWorkflowId());
    }

    @Override
    public NodeType getNodeType() {
        return nodeType;
    }
}
