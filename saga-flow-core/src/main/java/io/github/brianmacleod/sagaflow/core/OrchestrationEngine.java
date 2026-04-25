package io.github.brianmacleod.sagaflow.core;

import io.github.brianmacleod.sagaflow.api.*;
import io.github.brianmacleod.sagaflow.api.exception.SagaDefinitionNotFoundException;
import io.github.brianmacleod.sagaflow.api.exception.SagaStepException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.*;

/**
 * TODO
 */
@RequiredArgsConstructor
@Slf4j
class OrchestrationEngine {

    private final SagaRegistry sagaRegistry;
    private final SagaStore sagaStore;

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(Runtime.getRuntime().availableProcessors());

    /**
     * TODO
     * @param instance
     */
    public <C extends SagaContext> void start(SagaInstance<C> instance) {
        startFromStep(instance, 0);
    }

    /**
     * TODO
     * @param instance
     * @param stepIndex
     */
    private <C extends SagaContext> void startFromStep(
            SagaInstance<C> instance, int stepIndex) {

        Saga<C> saga = null;
        try {
            saga = getDefinition(instance);
        }
        catch (SagaDefinitionNotFoundException e) {
            // TODO: Trigger any compensations. This includes setting the status to COMPENSATING, executing the compensation, and then updating the status to FAILED
            return;
        }

        C context = instance.getContext();

        final RetryPolicy defaultRetryPolicy = saga.getDefaultRetryPolicy();
        final Duration defaultTimeout = saga.getDefaultTimeout();
        List<SagaStep<C>> stepList = saga.getSteps();

        while (stepIndex < stepList.size()) {
            SagaStep<C> step = stepList.get(stepIndex);

            // TODO: idempotency check

            instance.setStepIndex(stepIndex);
            instance.setStatus(SagaStatus.RUNNING);
            instance.setModTime(Instant.now());
            sagaStore.save(instance);

            StepResult result = executeStep(step, stepIndex, context, defaultRetryPolicy, defaultTimeout);

            sagaStore.addStepResult(instance.getId(), result);

            // TODO: update idempotency guards

            if (result.isSuccessful()) {

                // TODO: Implement this
            } else {

            }
        }

        updateStatus(instance, SagaStatus.COMPLETED);

    }

    /**
     * TODO
     * @param step
     * @param stepIndex
     * @param context
     * @param defaultRetryPolicy
     * @param defaultTimeout
     * @return
     * @param <C>
     */
    private <C extends SagaContext> StepResult executeStep(
            SagaStep<C> step,
            int stepIndex,
            C context,
            RetryPolicy defaultRetryPolicy,
            Duration defaultTimeout) {

        final RetryPolicy retryPolicy = Objects.requireNonNullElse(
                step.getRetryPolicy(),
                defaultRetryPolicy);

        int attemptNum = 1;
        Throwable error = null;
        SagaContext updatedContext = context;

        final Instant startTime = Instant.now();
        while (attemptNum <= retryPolicy.getMaxAttempts()) {
            error = null;
            try {
                updatedContext = submitStepForExecution(step, context, defaultTimeout);
            } catch (SagaStepException | TimeoutException e) {
                error = e;
            }

            if (error == null || retryPolicy.shouldRetry(attemptNum, error)) {
                break;
            } else {
                attemptNum++;
            }
        }

        Duration elapsedTime =  Duration.between(startTime, Instant.now());

        if (error == null) {
            return StepResult.success(
                    step.getName(),
                    stepIndex,
                    attemptNum,
                    updatedContext,
                    elapsedTime);
        } else {
            return StepResult.failure(
                    step.getName(),
                    stepIndex,
                    attemptNum,
                    updatedContext,
                    elapsedTime,
                    error);
        }
    }

    /**
     * TODO
     * @param instance
     * @return
     * @param <C>
     * @throws SagaDefinitionNotFoundException
     */
    private <C extends SagaContext> Saga<C> getDefinition(
            SagaInstance<C> instance) throws SagaDefinitionNotFoundException {

        Optional<Saga<C>> opt = sagaRegistry.lookup(instance.getType());
        if (opt.isPresent()) {
            return opt.get();
        } else {
            throw new SagaDefinitionNotFoundException();
        }
    }

    /**
     * TODO
     * @param step
     * @param context
     * @param defaultTimeout
     * @return
     * @param <C>
     * @throws SagaStepException
     * @throws TimeoutException
     */
    private <C extends SagaContext> C submitStepForExecution(
            SagaStep<C> step,
            C context,
            Duration defaultTimeout) throws SagaStepException, TimeoutException {

        CompletableFuture<C> future = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return step.execute(context);
                    } catch (SagaStepException e) {
                        throw new CompletionException(e);
                    }
                },
                scheduler
        );

        final Duration timeout = Objects.requireNonNullElse(step.getTimeout(), defaultTimeout);

        try {
            return future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        }
        catch (ExecutionException | InterruptedException e) {
            Throwable cause = e.getCause();
            if (cause instanceof SagaStepException stepException) {
                throw stepException;
            } else {
                String msg = "Step execution failed: " + cause.getMessage();
                throw new SagaStepException(msg, cause);
            }
        } catch (TimeoutException e) {
            future.cancel(true);
            throw e;
        }
    }
}
