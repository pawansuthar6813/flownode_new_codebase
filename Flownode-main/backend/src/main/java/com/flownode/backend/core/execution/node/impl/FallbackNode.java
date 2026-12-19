package com.flownode.backend.core.execution.node.impl;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.Node;
import com.flownode.backend.core.execution.node.NodeType;

/**
 * A wrapper node that executes a fallback operation if the primary node exhausts all retries and fails.
 */
public class FallbackNode extends BaseNode {
    private final Node primaryNode;
    private final Node fallbackNode;

    public FallbackNode(String nodeName, String nodeId, Node primaryNode, Node fallbackNode) {
        super(nodeName, nodeId, NodeType.FALLBACK);
        this.primaryNode = primaryNode;
        this.fallbackNode = fallbackNode;
    }

    @Override
    protected void process(WorkflowExecutionContext context) {
        try {
            primaryNode.execute(context);
        } catch (Exception e) {
            System.out.println("Primary node failed, executing fallback for node: " + nodeId);
            fallbackNode.execute(context);
        }
    }

    @Override
    public NodeType getNodeType() {
        return nodeType; // Returns the protected field initialized in the BaseNode constructor
    }
}