package com.flownode.backend.core.time;

public interface TimerService {
    void scheduleWakeup(String workflowId, String nodeId, long delayMillis);
}