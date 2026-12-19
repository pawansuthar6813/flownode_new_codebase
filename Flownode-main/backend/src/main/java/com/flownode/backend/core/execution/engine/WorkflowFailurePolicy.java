package com.flownode.backend.core.execution.engine;

public enum WorkflowFailurePolicy {
    FAIL_FAST,
    CONTINUE_ON_FAILURE,
    COMPENSATE_ON_FAILURE
}