package io.github.brianmacleod.sagaflow.api;

import java.util.Optional;

/**
 * TODO
 */
public interface SagaStore {

    /**
     * TODO
     * @param instance
     * @param <C>
     */
    <C extends SagaContext> void save(SagaInstance<C> instance); // TODO: Should this and the others below be SagaInstance<?>?

    /**
     * TODO
     * @param id
     * @return
     */
    Optional<SagaInstance<?>> find(String id);
}