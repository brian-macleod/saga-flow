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
    <C extends SagaContext> void save(SagaInstance<C> instance);

    /**
     * TODO
     * @param sagaId
     * @param result
     */
    void addStepResult(String sagaId, StepResult result);

    /******************************************************************************************************************/
    /******************************************************************************************************************/
    /******************************************************************************************************************/
    /******************************************************************************************************************/

    /**
     * TODO
     * @param sagaId
     * @return
     */
    Optional<SagaInstance<?>> find(String sagaId);

    /**
     * TODO
     * @param sagaId
     * @param stepIndex
     * @param status
     */
    void updateStepStatus(String sagaId, int stepIndex, StepStatus status);
}