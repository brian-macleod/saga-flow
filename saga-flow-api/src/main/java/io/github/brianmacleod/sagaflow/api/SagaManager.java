package io.github.brianmacleod.sagaflow.api;

import io.github.brianmacleod.sagaflow.api.exception.DuplicateSagaException;
import io.github.brianmacleod.sagaflow.api.exception.SagaDefinitionNotFoundException;

/**
 * TODO
 */
public interface SagaManager {
    /**
     * TODO
     * @param type      the type of saga that should be started
     * @param context   the saga's context
     * @return the ID of the saga that was started
     * @param <C> TODO
     */
    <C extends SagaContext> String start(SagaType<C> type, C context)
        throws SagaDefinitionNotFoundException; // TODO: Figure out how to format this

    /**
     * TODO
     * @param sagaId
     * @return
     */
    SagaInstance getStatus(String sagaId);

    /**
     * TODO
     * @param sagaId
     */
    void retry(String sagaId);

    /**
     * TODO
     * @param saga
     */
    void register(Saga<?> saga) throws DuplicateSagaException;
}
