package io.github.brianmacleod.sagaflow.api.exception;

/**
 * TODO
 */
public class SagaDefinitionNotFoundException extends Exception {

    /**
     * TODO
     */
    public SagaDefinitionNotFoundException() {
        super("No saga defined for the given type");
    }

    /**
     * TODO
     * @param message
     */
    public SagaDefinitionNotFoundException(String message) {
        super(message);
    }
}
