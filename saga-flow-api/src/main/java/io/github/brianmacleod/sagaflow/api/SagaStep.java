package io.github.brianmacleod.sagaflow.api;

import io.github.brianmacleod.sagaflow.api.exception.SagaStepException;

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
    C execute(C context) throws SagaStepException;

    /**
     * TODO
     * @param context
     */
    void compensate(C context); // TODO: Should this return the context too?
                                // TODO: Should this throw a SagaStepException?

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
