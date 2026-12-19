package com.flownode.backend.core.execution.config;

import java.util.concurrent.TimeUnit;

public class TimeoutConfig {
    private final long duration;
    private final TimeUnit unit;

    public TimeoutConfig(long duration, TimeUnit unit) {
        this.duration = duration;
        this.unit = unit;
    }

    public long getDuration() { return duration; }
    public TimeUnit getUnit() { return unit; }
}