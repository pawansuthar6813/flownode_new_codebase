package com.flownode.backend.core.execution.node.impl.condition;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;

public abstract class ConditionNode extends BaseNode {

    public ConditionNode(String nodeName, String nodeId){
        super(nodeName, nodeId, NodeType.CONDITION);
    }

    @Override
    protected void process(WorkflowExecutionContext context) {

        boolean result = evaluate(context);

        context.setConditionResult(nodeId, result);

        System.out.println(
                nodeName + " → Condition result = " + result
        );
    }

    @Override
    public NodeType getNodeType() {
        return nodeType;
    }

    // Subclasses define decision logic
    protected abstract boolean evaluate(WorkflowExecutionContext context);
}
