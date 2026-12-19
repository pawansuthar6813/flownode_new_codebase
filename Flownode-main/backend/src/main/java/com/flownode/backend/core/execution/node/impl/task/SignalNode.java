package com.flownode.backend.core.execution.node.impl.task;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;

/**
 * Halts execution until an external signal is fired and routes payload into the context.
 */
public class SignalNode extends BaseNode {
    private final String signalName;

    public SignalNode(String signalName, String nodeId) {
        super("SIGNAL_NODE", nodeId, NodeType.SIGNAL);
        this.signalName = signalName;
    }

    @Override
    public NodeType getNodeType(){ return NodeType.SIGNAL;}

    @Override
    protected void process(WorkflowExecutionContext context) {
        System.out.println("Signal received: " + signalName + " at node: " + nodeId);
        context.put(signalName + "_received", true);
    }
}