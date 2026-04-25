package io.github.brianmacleod.sagaflow.test;

import io.github.brianmacleod.sagaflow.api.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TODO
 */
public class InMemorySagaStore implements SagaStore {

    private record StepKey(String sagaId, int stepIndex) {};

    final Map<String, SagaInstance<?>> instanceMap = new ConcurrentHashMap<>();
    final Map<StepKey, StepStatus>  stepStatusMap = new ConcurrentHashMap<>();
    final Map<StepKey, List<StepResult>> stepResultMap = new ConcurrentHashMap<>();

    /**
     * TODO
     *
     * @param sagaId
     * @param result
     */
    @Override
    public void addStepResult(String sagaId, StepResult result) {
        final int stepIndex = result.getStepIndex();
        final StepStatus status = StepStatus.fromStepResult(result);

        // Update the step's status
        updateStepStatus(sagaId, stepIndex, status);

        // Add the new result to the list of results
        var key = new StepKey(sagaId, stepIndex);
        List<StepResult> resultList = stepResultMap.computeIfAbsent(key, k -> new ArrayList<>());
        resultList.add(result);
    }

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
    public Optional<SagaInstance<?>> find(String sagaId) {
        SagaInstance<?> instance = instanceMap.get(sagaId);
        if (instance != null) {
            // Create a copy to ensure that the caller can't modify our cached instances
            instance = new  SagaInstance<>(instance);
        }
        return Optional.ofNullable(instance);
    }

    /**
     * TODO
     *
     * @param sagaId
     * @param stepIndex
     * @param status
     */
    @Override
    public void updateStepStatus(String sagaId, int stepIndex, StepStatus status) {
        var key = new StepKey(sagaId, stepIndex);
        stepStatusMap.put(key, status);
    }
}
