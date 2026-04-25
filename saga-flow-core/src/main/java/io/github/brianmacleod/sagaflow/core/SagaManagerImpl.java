package io.github.brianmacleod.sagaflow.core;

import io.github.brianmacleod.sagaflow.api.*;
import io.github.brianmacleod.sagaflow.api.exception.DuplicateSagaException;
import io.github.brianmacleod.sagaflow.api.exception.SagaDefinitionNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * TODO
 */
@RequiredArgsConstructor
@Slf4j
public class SagaManagerImpl implements SagaManager {

    // TODO: Review all of these members and determine if any would be better off being constructed within this class
    private final SagaStore sagaStore;
    private final OrchestrationEngine orchestrationEngine;

    private static final SagaRegistry sagaRegistry = new SagaRegistry(); // TODO: Should this be injected as well?

    /**
     * {@inheritDoc}
     */
    @Override
    public <C extends SagaContext> String start(
        SagaType<C> type,
        C context
    ) throws SagaDefinitionNotFoundException {

        Optional<Saga<C>> opt = sagaRegistry.lookup(type);
        if (opt.isEmpty()) {
            throw new SagaDefinitionNotFoundException();
        }

        var instance = new SagaInstance<C>(type, context);
        sagaStore.save(instance);

        log.info("Saga created:\n" +
                "\tID: {}\n"+
                "\tType: {}",
                instance.getId(),
                type.name());

        Saga<C> definition = opt.get();
        SagaExecutionMode mode = definition.getMode();
        switch (mode) { // TODO: Implement this
            case CHOREOGRAPHY -> throw new UnsupportedOperationException("Choreographed saga definitions are not currently supported");
            case ORCHESTRATION -> orchestrationEngine.start(instance);
            default -> throw new IllegalStateException("Unknown execution mode: " + mode);
        }

        return instance.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SagaInstance getStatus(String sagaId) {
        // TODO:
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void retry(String sagaId) {
        // TODO:
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void register(Saga<?> saga) throws DuplicateSagaException {
        sagaRegistry.register(saga);
    }
}
