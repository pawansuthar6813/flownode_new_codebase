package com.flownode.backend.core.execution.node.impl.condition;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;

public class GreaterThanNode extends ConditionNode{

    private final double val1;
    private final double val2;

    public GreaterThanNode(String nodeId, double val1, double val2){
        super("GREATER_THAN_NODE", nodeId);
        this.val1 = val1;
        this.val2 = val2;
    }

    @Override
    protected boolean evaluate(WorkflowExecutionContext context) {
        return val1 > val2;
    }
}