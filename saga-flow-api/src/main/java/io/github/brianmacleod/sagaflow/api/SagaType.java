package io.github.brianmacleod.sagaflow.api;

/**
 * TODO
 * @param name
 * @param contextType
 * @param <C>
 */
public final record SagaType<C extends SagaContext>(String name, Class<C> contextType) { }
