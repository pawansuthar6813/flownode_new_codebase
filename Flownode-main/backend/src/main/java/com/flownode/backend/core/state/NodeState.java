package com.flownode.backend.core.state;

public enum NodeState {
    CREATED,
    READY,
    RUNNING,
    PENDING,
    COMPLETED,
    FAILED,
    SKIPPED,
    WAITING
}