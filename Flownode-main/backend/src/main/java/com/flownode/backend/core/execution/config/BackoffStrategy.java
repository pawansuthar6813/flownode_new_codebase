package com.flownode.backend.core.execution.config;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Defines the wait time between node execution retry attempts.
 */
public interface BackoffStrategy {

    long getDelayMillis(int attempt);

    class Fixed implements BackoffStrategy {
        private final long delayMillis;
        public Fixed(long delayMillis) { this.delayMillis = delayMillis; }
        @Override public long getDelayMillis(int attempt) { return delayMillis; }
    }

    class Exponential implements BackoffStrategy {
        private final long initialDelay;
        private final double multiplier;
        public Exponential(long initialDelay, double multiplier) {
            this.initialDelay = initialDelay;
            this.multiplier = multiplier;
        }
        @Override public long getDelayMillis(int attempt) {
            return (long) (initialDelay * Math.pow(multiplier, attempt - 1));
        }
    }

    class JitteredExponential extends Exponential {
        private final double jitterFactor;
        public JitteredExponential(long initialDelay, double multiplier, double jitterFactor) {
            super(initialDelay, multiplier);
            this.jitterFactor = jitterFactor;
        }
        @Override public long getDelayMillis(int attempt) {
            long baseDelay = super.getDelayMillis(attempt);
            double jitter = baseDelay * jitterFactor * (ThreadLocalRandom.current().nextDouble() - 0.5) * 2;
            return Math.max(0, baseDelay + (long) jitter);
        }
    }
}