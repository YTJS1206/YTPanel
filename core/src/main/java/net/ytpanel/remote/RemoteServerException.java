package net.ytpanel.remote;

public class RemoteServerException extends Exception {
    private final int status;

    public RemoteServerException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
