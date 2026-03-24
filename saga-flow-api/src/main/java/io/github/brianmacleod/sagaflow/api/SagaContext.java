package io.github.brianmacleod.sagaflow.api;

import java.io.Serializable;
import java.util.Map;

/**
 * TODO
 */
public interface SagaContext extends Serializable {

    /**
     * TODO
     * @return
     */
    String getSagaId();

    /**
     * TODO
     * @return
     */
    Map<String, Object> getAttributes();

    /**
     * TODO
     * @param key
     * @return
     */
    Object getAttribute(String key);

    /**
     * TODO
     * @param key
     * @param value
     */
    void setAttribute(String key, Object value);
}
