package cn.ytpanel.api.exception;

/**
 * Thrown when an extension uses an API handle after that extension was unloaded.
 *
 * <p>Every child API obtained from the root YTPanel API shares the root handle's
 * lifetime and becomes unavailable at the same time.</p>
 */
public final class APIUnavailableException extends YTPanelAPIException {
    public APIUnavailableException(String message) {
        super(message);
    }
}
