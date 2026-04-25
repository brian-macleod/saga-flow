package io.github.brianmacleod.sagaflow.api;

import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public class StepResult {

    /**
     * TODO
     */
    public enum Status {

        /** TODO */
        SUCCESS,

        /** TODO */
        FAILED,

        /** TODO */
        COMPENSATED,

        /** TODO */
        COMPENSATION_FAILED
    }

    /**
     * TODO
     */
    @Getter
    private final String stepName;

    /**
     * TODO
     */
    @Getter
    private final int stepIndex;

    /**
     * TODO
     */
    @Getter
    private final int attemptNumber;

    /**
     * TODO
     */
    @Getter
    private final Status status;

    /**
     * TODO
     */
    @Getter
    private final SagaContext context;

    /**
     * TODO
     */
    @Getter
    private final Instant timeRecorded;

    /**
     * TODO
     */
    @Getter
    private final Duration executionTime;

    /**
     * TODO
     */
    @Getter
    private final Throwable error;

    /**
     * TODO
     * @param stepName
     * @param stepIndex
     * @param attemptNum
     * @param status
     * @param context
     * @param executionTime
     */
    private StepResult(
            String stepName,
            int stepIndex,
            int attemptNum,
            Status status,
            SagaContext context,
            Duration executionTime) {
        this(stepName, stepIndex, attemptNum, status, context, executionTime, null);
    }

    /**
     * TODO
     * @param stepName
     * @param stepIndex
     * @param attemptNum
     * @param status
     * @param context
     * @param executionTime
     * @param error
     */
    private StepResult(
            String stepName,
            int stepIndex,
            int attemptNum,
            Status status,
            SagaContext context,
            Duration executionTime,
            Throwable error) {
        this.stepName = Objects.requireNonNull(stepName, "The step name cannot be null");
        this.stepIndex = stepIndex;
        this.attemptNumber = attemptNum;
        this.status = Objects.requireNonNull(status,  "The status cannot be null");
        this.context = Objects.requireNonNull(context,  "The context cannot be null");
        this.timeRecorded = Instant.now();
        this.executionTime = Objects.requireNonNull(
                executionTime, "The execution time cannot be null");
        this.error = error;

        if ((status == Status.FAILED || status == Status.COMPENSATION_FAILED) && error == null) {
            throw new IllegalArgumentException("An error must be provided for failed steps");
        } else if ((status == Status.SUCCESS || status == Status.FAILED) && error != null) {
            throw new IllegalArgumentException("An error was provided for a successful step");
        }
    }

    /**
     * TODO
     * @param stepName
     * @param stepIndex
     * @param attemptNum
     * @param context
     * @param duration
     * @return
     */
    public static StepResult success(
            String stepName,
            int stepIndex,
            int attemptNum,
            SagaContext context,
            Duration duration) {
        return new StepResult(stepName, stepIndex, attemptNum, Status.SUCCESS, context, duration);
    }

    /**
     * TDODO
     * @param stepName
     * @param stepIndex
     * @param attemptNum
     * @param context
     * @param duration
     * @param error
     * @return
     */
    public static StepResult failure(
            String stepName,
            int stepIndex,
            int attemptNum,
            SagaContext context,
            Duration duration,
            Throwable error) {
        return new StepResult(
                stepName,
                stepIndex,
                attemptNum,
                Status.FAILED,
                context,
                duration,
                error);
    }

    /**
     * TODO
     * @param stepName
     * @param stepIndex
     * @param attemptNum
     * @param context
     * @param duration
     * @return
     */
    public static StepResult compensated(
            String stepName,
            int stepIndex,
            int attemptNum,
            SagaContext context,
            Duration duration) {
        return new StepResult(
                stepName,
                stepIndex,
                attemptNum,
                Status.COMPENSATED,
                context,
                duration);
    }

    /**
     * TDODO
     * @param stepName
     * @param stepIndex
     * @param attemptNum
     * @param context
     * @param duration
     * @param error
     * @return
     */
    public static StepResult compensationFailed(
            String stepName,
            int stepIndex,
            int attemptNum,
            SagaContext context,
            Duration duration,
            Throwable error) {
        return new StepResult(
                stepName,
                stepIndex,
                attemptNum,
                Status.COMPENSATION_FAILED,
                context,
                duration,
                error);
    }

    /**
     * TODO
     * @return
     */
    public boolean isSuccessful() {
        return status == Status.SUCCESS;
    }

    /**
     * TODO
     * @return
     */
    public boolean isFailed() {
        return status == Status.FAILED;
    }

    /**
     * TODO
     * @return
     */
    public boolean isCompensated() {
        return status == Status.COMPENSATED;
    }

    /**
     * TODO
     * @return
     */
    public boolean isCompensationFailed() {
        return status == Status.COMPENSATION_FAILED;
    }
}
