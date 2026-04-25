package io.github.brianmacleod.sagaflow.api;

import java.time.Duration;
import java.util.List;

/**
 * TODO
 * @param <C>
 */
public interface Saga<C extends SagaContext> {

    /**
     * TODO
     * @return
     */
    RetryPolicy getDefaultRetryPolicy();

    /**
     * TODO
     * @return
     */
    Duration getDefaultTimeout();

    /**
     * TODO
     * @return
     */
    SagaExecutionMode getMode();

    /**
     * TODO
     * @return
     */
    SagaType<C> getType();

    /**
     * TODO
     * @return
     */
    List<SagaStep<C>> getSteps();
}
