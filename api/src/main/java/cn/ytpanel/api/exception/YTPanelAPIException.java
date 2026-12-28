package cn.ytpanel.api.exception;

/**
 * Base runtime exception for failures reported by the YTPanel extension API.
 *
 * <p>Callers may catch this type for general API failures or catch a concrete
 * subtype when recovery depends on the failure category.</p>
 */
public abstract class YTPanelAPIException extends RuntimeException {
    /**
     * Creates an API exception with a descriptive message.
     *
     * @param message failure description
     */
    protected YTPanelAPIException(String message) {
        super(message);
    }

    /**
     * Creates an API exception with a descriptive message and original cause.
     *
     * @param message failure description
     * @param cause underlying failure
     */
    protected YTPanelAPIException(String message, Throwable cause) {
        super(message, cause);
    }
}
