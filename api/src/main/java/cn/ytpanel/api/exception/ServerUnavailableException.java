package cn.ytpanel.api.exception;

/**
 * Thrown when an operation requires a Minecraft server implementation but
 * YTPanel has not attached one or the server is no longer available.
 */
public final class ServerUnavailableException extends YTPanelAPIException {
    public ServerUnavailableException(String message) {
        super(message);
    }
}
