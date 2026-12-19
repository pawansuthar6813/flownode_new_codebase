package com.flownode.backend.core.execution.config;

import java.util.Set;

public class RetryConfig {
    private final int maxAttempts;
    private final Set<Class<? extends Throwable>> retryableExceptions;
    private final BackoffStrategy backoffStrategy;

    public RetryConfig(int maxAttempts, Set<Class<? extends Throwable>> retryableExceptions, BackoffStrategy backoffStrategy) {
        this.maxAttempts = maxAttempts;
        this.retryableExceptions = retryableExceptions;
        this.backoffStrategy = backoffStrategy;
    }

    public int getMaxAttempts() { return maxAttempts; }
    public Set<Class<? extends Throwable>> getRetryableExceptions() { return retryableExceptions; }
    public BackoffStrategy getBackoffStrategy() { return backoffStrategy; }
}