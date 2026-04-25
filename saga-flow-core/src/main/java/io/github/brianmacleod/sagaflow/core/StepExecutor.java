package io.github.brianmacleod.sagaflow.core;

import io.github.brianmacleod.sagaflow.api.RetryPolicy;
import io.github.brianmacleod.sagaflow.api.SagaContext;
import io.github.brianmacleod.sagaflow.api.SagaStep;
import io.github.brianmacleod.sagaflow.api.exception.SagaStepException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.*;

/**
 * TODO
 */
@Component
@Slf4j
class StepExecutor {

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(Runtime.getRuntime().availableProcessors());

    public <C extends SagaContext> C execute(
            SagaStep<C> step,
            C context,
            RetryPolicy retryPolicy,
            Duration timeout) {

        int numAttempts = 0;
        while (numAttempts < retryPolicy.getMaxAttempts()) {
            numAttempts++;


        }
    }

//    public <C extends SagaContext> C execute(
//            SagaStep<C> step,
//            C context,
//            RetryPolicy policy,
//            Duration timeout) throws Exception {
//
//        int attempt = 0;
//        Duration delay = policy.getInitialDelay();
//        Exception lastException = null;
//
//        while (attempt < policy.getMaxAttempts()) {
//            attempt++;
//            log.debug("Executing step '{}' attempt {}/{}", step.getName(), attempt, policy.getMaxAttempts());
//
//            try {
//                return executeWithTimeout(step, context, timeout);
//
//            } catch (Exception e) {
//                lastException = e;
//
//                if (isNonRetriable(e, policy)) {
//                    log.warn("Step '{}' raised non-retriable exception {}: {}",
//                            step.getName(), e.getClass().getSimpleName(), e.getMessage());
//                    throw e;
//                }
//
//                if (attempt < policy.getMaxAttempts()) {
//                    log.warn("Step '{}' attempt {} failed ({}), retrying in {}ms...",
//                            step.getName(), attempt, e.getMessage(), delay.toMillis());
//                    Thread.sleep(delay.toMillis());
//                    delay = capDelay(delay.multipliedBy((long) policy.getBackoffMultiplier()), policy.getMaxDelay());
//                }
//            }
//        }
//
//        throw new StepRetryExhaustedException(
//                String.format("Step '%s' failed after %d attempts", step.getName(), attempt),
//                lastException);
//    }

    /**
     * TODO
     * @param step
     * @param context
     * @param timeout
     * @return
     * @param <C>
     * @throws Exception
     */
    private <C extends SagaContext> C executeWithTimeout(
            SagaStep<C> step, C context, Duration timeout) throws Exception {

        CompletableFuture<C> future = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return step.execute(context);
                    }
                    catch (SagaStepException e) {
                        throw new CompletionException(e);
                    }
                },
                scheduler
        );

        try {
            return future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        }
        catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof SagaStepException stepException) {
                throw stepException;
            } else {
                String msg = "Step execution failed: " + cause.getMessage();
                throw new SagaStepException(msg, cause);
            }
        }
        catch (TimeoutException e) {
            future.cancel(true);
            throw e;
        }
    }
}
