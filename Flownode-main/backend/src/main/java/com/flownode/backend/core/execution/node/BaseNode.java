package com.flownode.backend.core.execution.node;

import com.flownode.backend.core.execution.config.RetryConfig;
import com.flownode.backend.core.execution.config.TimeoutConfig;
import com.flownode.backend.core.execution.context.WorkflowExecutionContext;

public abstract class BaseNode implements Node {
    protected String nodeName;
    protected final String nodeId;
    protected final NodeType nodeType;

    protected RetryConfig retryConfig;
    protected TimeoutConfig timeoutConfig;

    public BaseNode(String nodeName, String nodeId, NodeType nodeType) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.nodeType = nodeType;
    }

    @Override
    public String getNodeId() { return this.nodeId; }

    @Override
    public final void execute(WorkflowExecutionContext context) {
        if (context.isCancelled()) return;

        try {
            beforeExecute(context);
            context.recordExecution(nodeId);
            process(context);
            afterExecute(context);
        } catch (Exception e) {
            onFailure(context, e);
            throw new RuntimeException("Node execution failed : " + nodeId, e);
        }
    }

    protected abstract void process(WorkflowExecutionContext context);

    protected void beforeExecute(WorkflowExecutionContext context) {}
    protected void afterExecute(WorkflowExecutionContext context) {}
    protected void onFailure(WorkflowExecutionContext context, Exception e) {}

    public RetryConfig getRetryConfig() { return retryConfig; }
    public void setRetryConfig(RetryConfig retryConfig) { this.retryConfig = retryConfig; }

    public TimeoutConfig getTimeoutConfig() { return timeoutConfig; }
    public void setTimeoutConfig(TimeoutConfig timeoutConfig) { this.timeoutConfig = timeoutConfig; }
}