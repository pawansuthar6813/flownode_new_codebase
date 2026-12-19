package com.flownode.backend.core.execution.context;

public class NodeFailureRecord {
    private final Throwable exception;
    private final int attempt;
    private final long timestamp;

    public NodeFailureRecord(Throwable exception, int attempt, long timestamp) {
        this.exception = exception;
        this.attempt = attempt;
        this.timestamp = timestamp;
    }

    public Throwable getException() { return exception; }
    public int getAttempt() { return attempt; }
    public long getTimestamp() { return timestamp; }
}