package com.flownode.backend.core.execution.engine;

import com.flownode.backend.core.execution.config.RetryConfig;
import com.flownode.backend.core.execution.context.NodeFailureRecord;
import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.Node;

/**
 * Intercepts node execution to apply retry policies and backoff strategies.
 */
public class RetryExecutor {

    private final NodeExecutor delegate;

    public RetryExecutor(NodeExecutor delegate) {
        this.delegate = delegate;
    }

    public void executeNode(Node node, WorkflowExecutionContext context) {
        if (!(node instanceof BaseNode)) {
            delegate.executeNode(node, context);
            return;
        }

        BaseNode baseNode = (BaseNode) node;
        RetryConfig retryConfig = baseNode.getRetryConfig();

        if (retryConfig == null) {
            delegate.executeNode(node, context);
            return;
        }

        int attempt = 1;
        while (true) {
            try {
                if (context.isCancelled()) return;
                delegate.executeNode(node, context);
                return;
            } catch (Exception e) {
                context.addFailureRecord(node.getNodeId(), new NodeFailureRecord(e, attempt, System.currentTimeMillis()));

                if (attempt >= retryConfig.getMaxAttempts() || !isRetryable(e, retryConfig)) {
                    throw e;
                }
                try {
                    Thread.sleep(retryConfig.getBackoffStrategy().getDelayMillis(attempt));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted for node: " + node.getNodeId(), ie);
                }
                attempt++;
            }
        }
    }

    private boolean isRetryable(Exception e, RetryConfig config) {
        if (config.getRetryableExceptions() == null || config.getRetryableExceptions().isEmpty()) {
            return true;
        }
        for (Class<? extends Throwable> retryable : config.getRetryableExceptions()) {
            if (retryable.isAssignableFrom(e.getClass())) {
                return true;
            }
        }
        return false;
    }
}