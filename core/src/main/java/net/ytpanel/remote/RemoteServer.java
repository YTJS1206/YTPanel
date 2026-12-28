package net.ytpanel.remote;

public class RemoteServer {
    public String id;
    public String name;
    public String url;
    public String accessKey;

    public RemoteServer() {
    }

    public RemoteServer(String id, String name, String url, String accessKey) {
        this.id = id;
        this.name = name;
        this.url = url;
        this.accessKey = accessKey;
    }
}
