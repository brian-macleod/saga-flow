package io.github.brianmacleod.sagaflow.core;

import io.github.brianmacleod.sagaflow.api.Saga;
import io.github.brianmacleod.sagaflow.api.SagaContext;
import io.github.brianmacleod.sagaflow.api.SagaType;
import io.github.brianmacleod.sagaflow.api.exception.DuplicateSagaException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TODO
 */
@Slf4j
@Component
class SagaRegistry { // TODO: Consider breaking this module up into separate packages

    private final Map<SagaType<?>, Saga<?>> registeredSagas = new ConcurrentHashMap<>();

    /**
     * TODO
     * @param saga
     * @throws DuplicateSagaException
     */
    public <C extends SagaContext> void register(Saga<C> saga) throws DuplicateSagaException {
        final SagaType<C> type = saga.getType();
        Saga<?> prevSaga = registeredSagas.putIfAbsent(type, saga);
        if (prevSaga != null) {
            throw new DuplicateSagaException(
                "A saga definition is already registered for the type: " + saga.getType());
        }
        else {
            log.info("Saga definition registered: type={}, mode={}",
                     type.name(),
                     saga.getMode());
        }
    }

    /**
     * TODO
     * @param type
     * @return
     * @param <C>
     */
    public <C extends SagaContext> Optional<Saga<C>> lookup(SagaType<C> type) {
        Saga<?> saga =  registeredSagas.get(type);
        if (saga != null) {
            SagaType<?> tmpType = saga.getType();
            if (tmpType.equals(type)) {
                @SuppressWarnings("unchecked")
                Saga<C> ret = (Saga<C>)saga;
                return Optional.of(ret);
            }
        }
        return Optional.empty();
    }
}
