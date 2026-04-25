package io.github.brianmacleod.sagaflow.api;

import lombok.Getter;

import java.time.Duration;
import java.util.*;

/**
 * TODO
 */
public class RetryPolicy {

    /**
     * TODO
     */
    public static final RetryPolicy DEFAULT = RetryPolicy.builder()
        .maxAttempts(3)
        .backoffStrategy(ExponentialBackoff.DEFAULT)
        .build();

    /**
     * TODO
     */
    @Getter
    private final int maxAttempts;

    private final ExponentialBackoff backoffStrategy;
    private final Set<Class<? extends Throwable>> recoverable;
    private final Set<Class<? extends Throwable>> unrecoverable;

    /**
     * TODO
     * @param builder
     */
    private RetryPolicy(Builder builder) {
        this.maxAttempts = builder.maxAttempts;
        this.backoffStrategy = builder.backoffStrategy;
        this.recoverable = builder.recoverable;
        this.unrecoverable = builder.unrecoverable;
    }

    /**
     * TODO
     * @param nextAttempt
     * @return
     */
    public Duration calculateDelay(int nextAttempt) {
        return backoffStrategy.calculateDelay(nextAttempt);
    }

    /**
     * TODO
     * @param throwable
     * @return
     */
    public boolean shouldRetry(Throwable throwable) {
        if (hasType(throwable, unrecoverable)) {
            return false;
        }
        else {
            return recoverable.isEmpty() || hasType(throwable, recoverable);
        }
    }

    /**
     * TODO
     * @param currentAttempt
     * @param throwable
     * @return
     */
    public boolean shouldRetry(int currentAttempt, Throwable throwable) {
        return currentAttempt < maxAttempts && shouldRetry(throwable);
    }

    /**
     * TODO
     * @return
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * TODO
     * @param throwable
     * @param types
     * @return
     */
    private boolean hasType(Throwable throwable, Set<Class<? extends  Throwable>> types) {
        return types.stream().anyMatch(throwable.getClass()::isInstance);
    }

    /**
     * TODO
     */
    public static final class Builder {
        private int maxAttempts = 3;
        private ExponentialBackoff backoffStrategy =
            ExponentialBackoff.of(1000, 30000, 2.0);
        private final Set<Class<? extends Throwable>> recoverable = new HashSet<>();
        private final Set<Class<? extends Throwable>> unrecoverable = new HashSet<>();

        /**
         * TODO
         * @param maxAttempts
         * @return
         */
        public Builder maxAttempts(int maxAttempts) {
            if (maxAttempts < 1) {
                throw new IllegalArgumentException(
                    "The maximum number of attempts must be at least 1");
            }
            this.maxAttempts = maxAttempts;
            return this;
        }

        /**
         * TODO
         * @param backoffStrategy
         * @return
         */
        public Builder backoffStrategy(ExponentialBackoff backoffStrategy) {
            this.backoffStrategy =
                Objects.requireNonNull(
                    backoffStrategy,
            "The given backoff strategy cannot be null");
            return this;
        }

        /**
         * TODO
         * @param types
         * @return
         */
        @SafeVarargs
        public final Builder retryOn(Class<? extends Throwable>... types) {
            Collections.addAll(this.recoverable, types);
            return this;
        }

        /**
         * TODO
         * @param types
         * @return
         */
        @SafeVarargs
        public final Builder noRetryOn(Class<? extends Throwable>... types) {
            Collections.addAll(this.unrecoverable, types);
            return this;
        }

        /**
         * TODO
         * @return
         */
        public RetryPolicy build() {
            return new RetryPolicy(this);
        }
    }
}
