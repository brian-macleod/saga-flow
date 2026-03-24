package io.github.brianmacleod.sagaflow.api;

import java.time.Duration;

/**
 * TODO
 * @param <C>
 */
public interface SagaStep<C extends SagaContext> {

    /**
     * TODO
     * @return
     */
    String getName();

    /**
     * TODO
     * @param context
     * @return
     */
    C execute(C context);

    /**
     * TODO
     * @param context
     */
    void compensate(C context); // TODO: Should this return the context too?

    /**
     * TOOD
     * @return
     */
    default RetryPolicy getRetryPolicy() {
        return RetryPolicy.DEFAULT;
    }

    /**
     * TODO
     * @return
     */
    default Duration getTimeout() {
        return Duration.ofSeconds(30);
    }
}
