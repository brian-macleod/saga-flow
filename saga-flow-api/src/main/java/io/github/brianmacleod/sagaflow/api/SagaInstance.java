package io.github.brianmacleod.sagaflow.api;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * TODO
 * @param <C>
 */
public class SagaInstance<C extends SagaContext> {

    /**
     * The unique ID associated with this saga instance.
     * @return The unique ID associated with this saga instance.
     */
    @Getter // TODO: The IDE isn't rendering these JavaDocs correctly
    private final String id;

    /**
     * The type of the saga represented by this instance.
     * @return The type of saga represented by this instance.
     */
    @Getter
    private final SagaType<C> type;

    private final C context;
    private final Instant creationTime;
    private SagaStatus status; // TODO: Can this be calculated using an aggregate of the step statuses?;
    private int stepIndex;

    /**
     * TODO
     * @param type
     * @param context
     */
    public SagaInstance(SagaType<C> type, C context) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.context = context;
        this.creationTime = Instant.now();
        this.status = SagaStatus.CREATED;
        this.stepIndex = 0;
    }

    /**
     * TODO
     * @param other
     */
    public SagaInstance(SagaInstance<C> other) {
        this.id = other.id;
        this.type = other.type;
        this.context = other.context;
        this.creationTime = other.creationTime;
        this.status = other.status;
        this.stepIndex = other.stepIndex;
    }
}
