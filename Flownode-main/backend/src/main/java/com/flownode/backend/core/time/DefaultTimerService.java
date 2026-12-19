package com.flownode.backend.core.time;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DefaultTimerService implements TimerService {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    @Override
    public void scheduleWakeup(String workflowId, String nodeId, long delayMillis) {
        scheduler.schedule(() ->
                System.out.println("Timer fired for workflow=" + workflowId + ", node=" + nodeId),
                delayMillis,
                TimeUnit.MILLISECONDS
        );
    }
}