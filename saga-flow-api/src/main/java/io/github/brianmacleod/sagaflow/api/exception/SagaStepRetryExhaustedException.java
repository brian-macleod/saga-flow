package io.github.brianmacleod.sagaflow.api.exception;

import java.util.List;

/**
 * TODOs
 */
public class SagaStepRetryExhaustedException extends SagaStepException {

    private final List<Exception> exceptions;

    /**
     * TODO
     * @param message
     */
    public SagaStepRetryExhaustedException(String message, List<Exception> exceptions) {
        super(message);
        this.exceptions = exceptions;
    }

    /**
     * TODO
     * @return
     */
    public List<Exception> getExceptions() {
        return List.copyOf(exceptions);
    }
}
