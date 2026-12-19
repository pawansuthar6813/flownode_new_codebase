package com.flownode.backend.core.execution.node.impl.condition;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;

public class BooleanConditionNode extends ConditionNode {

    private String contextKey;

    public BooleanConditionNode(String nodeId, String contextKey) {
        super("BOOLEAN_CONDITION_NODE", nodeId);
        this.contextKey = contextKey;
    }

    @Override
    protected boolean evaluate(WorkflowExecutionContext context) {

        Object value = context.get(contextKey);

        return value instanceof Boolean && (Boolean) value;
    }
}
