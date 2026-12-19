package com.flownode.backend.core.execution.node;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.state.NodeState;


public interface Node {

    void execute(WorkflowExecutionContext context);

    String  getNodeId();

    NodeType getNodeType();
}
