package com.flownode.backend.core.execution.engine;

import com.flownode.backend.core.time.TimerService;

public class EngineServices {
    private final TimerService timerService;

    public EngineServices(TimerService timerService) {
        this.timerService = timerService;
    }

    public TimerService getTimerService() { return timerService; }
}