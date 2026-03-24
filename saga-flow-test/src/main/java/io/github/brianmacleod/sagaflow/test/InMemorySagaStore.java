package io.github.brianmacleod.sagaflow.test;

import io.github.brianmacleod.sagaflow.api.*;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TODO
 */
public class InMemorySagaStore implements SagaStore {

    final Map<String, SagaInstance<?>> instanceMap = new ConcurrentHashMap<>();

    /**
     * {@inheritDoc}
     */
    @Override
    public <C extends SagaContext> void save(SagaInstance<C> instance) {
        var copy = new SagaInstance<C>(instance); // Create a copy to prevent external modifications
        instanceMap.put(copy.getId(), copy);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<SagaInstance<?>> find(String id) {
        SagaInstance<?> instance = instanceMap.get(id);
        if (instance != null) {
            // Create a copy to ensure that the caller can't modify our cached instances
            instance = new  SagaInstance<>(instance);
        }
        return Optional.ofNullable(instance);
    }
}
