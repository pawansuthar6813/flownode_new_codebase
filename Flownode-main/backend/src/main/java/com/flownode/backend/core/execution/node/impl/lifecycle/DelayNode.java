package com.flownode.backend.core.execution.node.impl.lifecycle;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;

public class DelayNode extends BaseNode {
    private final long delayMillis;

    public DelayNode(long delayMillis, String nodeId) {
        super("DELAY_NODE", nodeId, NodeType.DELAY);
        this.delayMillis = delayMillis;
    }

    @Override
    public NodeType getNodeType() {return NodeType.DELAY; }

    @Override
    protected void process(WorkflowExecutionContext context) {
        if (delayMillis > 0) {
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Delay interrupted for node: " + nodeId, e);
            }
        }
    }
}