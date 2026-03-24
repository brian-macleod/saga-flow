package io.github.brianmacleod.sagaflow.api;

/**
 * TODO
 */
public enum SagaStatus {

    /** TODO */
    CREATED,

    /** TODO */
    RUNNING,

    /** TODO */
    COMPLETED,

    /** TODO */
    FAILED,

    /** TODO */
    COMPENSATING // TODO: Consider adding more fine-grained statues. Currently, this could be derived from the step statuses
}
