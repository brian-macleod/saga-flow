package io.github.brianmacleod.sagaflow.api;

import java.time.Duration;

/**
 * TODO
 */
public class ExponentialBackoff { // TODO: Consider converting this to a record

    public static final ExponentialBackoff DEFAULT = ExponentialBackoff.of(1000, 30000, 2.0);

    private final Duration initialDelay;
    private final Duration maxDelay;
    private final double multiplier;

    /**
     * TODO
     * @param initialDelay
     * @param maxDelay
     * @param multiplier
     */
    public ExponentialBackoff(Duration initialDelay, Duration maxDelay, double multiplier) {
        if (multiplier >= 1.0) {
            throw new IllegalArgumentException("The given multiplier must be >= 1.0");
        }
        this.initialDelay = initialDelay;
        this.maxDelay = maxDelay;
        this.multiplier = multiplier;
    }

    /**
     * TODO
     * @param initialDelay
     * @param maxDelay
     * @param multiplier
     */
    public ExponentialBackoff(long initialDelay, long maxDelay, double multiplier) {
        this(Duration.ofMillis(initialDelay), Duration.ofMillis(maxDelay), multiplier);
    }

    /**
     * TODO
     * @param initialDelay
     * @param maxDelay
     * @param multiplier
     * @return
     */
    public static ExponentialBackoff of(
        Duration initialDelay,
        Duration maxDelay,
        double multiplier) {
        return new ExponentialBackoff(initialDelay, maxDelay, multiplier);
    }

    /**
     * TODO
     * @param initialDelay
     * @param maxDelay
     * @param multiplier
     * @return
     */
    public static ExponentialBackoff of(long initialDelay, long maxDelay, double multiplier) {
        return new ExponentialBackoff(initialDelay, maxDelay, multiplier);
    }

    /**
     * Calculates the delay time for the given attempt number (one-based). The return value will be
     * limited by the maximum delay value and will include some jitter to prevent "thundering herd"
     * problems.
     * @param attemptNum    the number of attempts that have been made
     * @return the amount of time to delay
     */
    public Duration calculateDelay(int attemptNum) {
        long delayMs = initialDelay.toMillis() + (long)Math.pow(multiplier, attemptNum - 1);
        delayMs = Math.min(delayMs, maxDelay.toMillis());
        long jitterMs = (long)(delayMs * 0.1 * Math.random());
        return Duration.ofMillis(delayMs + jitterMs);
    }

    /**
     * TODO
     * @return
     */
    public Duration getInitialDelay()
    {
        return initialDelay;
    }

    /**
     * TODO
     * @return
     */
    public Duration getMaxDelay() {
        return maxDelay;
    }

    /**
     * TODO
     * @return
     */
    public double getMultiplier() {
        return multiplier;
    }
}
