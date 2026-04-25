package io.github.brianmacleod.sagaflow.api;

/**
 * TODO
 */
public enum StepStatus {

    /** TODO */
    PENDING,

    /** TODO */
    RUNNING,

    /** TODO */
    COMPLETED,

    /** TODO */
    FAILED,

    /** TODO */
    COMPENSATING,

    /** TODO */
    COMPENSATED,

    /** TODO */
    COMPENSATION_FAILED;

    /**
     * TODO
     * @param stepResult
     * @return
     */
    public static StepStatus fromStepResult(StepResult stepResult) { // TODO: Consider combining these two status types
        StepResult.Status status = stepResult.getStatus();
        return switch (status) {
            case SUCCESS -> StepStatus.COMPLETED;
            case FAILED -> StepStatus.FAILED;
            case COMPENSATED -> StepStatus.COMPENSATED;
            case COMPENSATION_FAILED -> StepStatus.COMPENSATION_FAILED;
            default -> throw new IllegalStateException("Unexpected status: " + status);
        };
    }
}
