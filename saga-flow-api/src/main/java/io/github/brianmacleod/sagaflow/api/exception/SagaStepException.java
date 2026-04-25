package io.github.brianmacleod.sagaflow.api.exception;

/**
 * TODO
 */
public class SagaStepException extends Exception {

    /**
     * TODO
     * @param message
     */
    public SagaStepException(String message) {
        super(message);
    }

    /**
     * TODO
     * @param message
     * @param cause
     */
    public SagaStepException(String message, Throwable cause) {
        super(message, cause);
    }
}
