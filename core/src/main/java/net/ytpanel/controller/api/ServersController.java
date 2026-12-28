package net.ytpanel.controller.api;

import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import io.javalin.validation.ValidationException;
import net.ytpanel.YTPanel;
import net.ytpanel.controller.BaseController;
import net.ytpanel.exception.StorageWriteException;
import net.ytpanel.remote.RemoteServer;
import net.ytpanel.remote.RemoteServerException;
import net.ytpanel.remote.RemoteServerManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ServersController extends BaseController {
    public ServersController(YTPanel plugin) {
        super(plugin);
    }

    public Handler getServers = ctx -> {
        HashMap<String, Object> obj = new HashMap<>();
        List<HashMap<String, Object>> servers = new ArrayList<>();

        HashMap<String, Object> local = new HashMap<>();
        local.put("id", RemoteServerManager.LOCAL_SERVER_ID);
        local.put("name", server.getServerType().getName());
        local.put("local", true);
        local.put("online", true);
        servers.add(local);

        for(RemoteServerManager.ServerStatus status : plugin.getRemoteServerManager().getStatuses()) {
            RemoteServer remote = plugin.getRemoteServerManager().getServer(status.id());
            if(remote == null) continue;

            HashMap<String, Object> item = new HashMap<>();
            item.put("id", remote.id);
            item.put("name", remote.name);
            item.put("url", remote.url);
            item.put("local", false);
            item.put("online", status.online());
            if(!status.online() && status.error() != null) item.put("error", status.error());
            servers.add(item);
        }

        obj.put("servers", servers);
        sendResponse(ctx, obj);
    };

    public Handler addServer = ctx -> {
        ServerRequestBodyType reqBody;
        try {
            reqBody = ctx.bodyValidator(ServerRequestBodyType.class)
                    .check(body -> body.name() != null && !body.name().isBlank(), "Server name is missing.")
                    .check(body -> body.url() != null && !body.url().isBlank(), "Server address is missing.")
                    .check(body -> body.accessKey() != null && !body.accessKey().isBlank(), "Access key is missing.")
                    .get();
        } catch(ValidationException e) {
            sendBodyValidationError(ctx, e);
            return;
        }

        try {
            RemoteServer added = plugin.getRemoteServerManager().addServer(reqBody.name(), reqBody.url(), reqBody.accessKey());
            HashMap<String, Object> obj = new HashMap<>();
            obj.put("id", added.id);
            sendResponse(ctx, obj);
        } catch(RemoteServerException e) {
            sendResponse(ctx, HttpStatus.forStatus(e.getStatus()), e.getMessage());
        } catch(StorageWriteException e) {
            sendStorageWriteError(ctx, e);
        }
    };

    public Handler updateServer = ctx -> {
        ServerRequestBodyType reqBody;
        try {
            reqBody = ctx.bodyValidator(ServerRequestBodyType.class)
                    .check(body -> body.name() != null && !body.name().isBlank(), "Server name is missing.")
                    .check(body -> body.url() != null && !body.url().isBlank(), "Server address is missing.")
                    .get();
        } catch(ValidationException e) {
            sendBodyValidationError(ctx, e);
            return;
        }

        final String id = ctx.pathParam("id");
        try {
            plugin.getRemoteServerManager().updateServer(id, reqBody.name(), reqBody.url(), reqBody.accessKey());
            sendResponse(ctx, HttpStatus.OK);
        } catch(RemoteServerException e) {
            sendResponse(ctx, HttpStatus.forStatus(e.getStatus()), e.getMessage());
        } catch(StorageWriteException e) {
            sendStorageWriteError(ctx, e);
        }
    };

    public Handler deleteServer = ctx -> {
        final String id = ctx.pathParam("id");
        try {
            plugin.getRemoteServerManager().deleteServer(id);
            sendResponse(ctx, HttpStatus.OK);
        } catch(RemoteServerException e) {
            sendResponse(ctx, HttpStatus.forStatus(e.getStatus()), e.getMessage());
        } catch(StorageWriteException e) {
            sendStorageWriteError(ctx, e);
        }
    };

    public Handler importServers = ctx -> {
        ImportRequestBodyType reqBody;
        try {
            reqBody = ctx.bodyValidator(ImportRequestBodyType.class)
                    .check(body -> body.servers() != null, "Server list is missing.")
                    .get();
        } catch(ValidationException e) {
            sendBodyValidationError(ctx, e);
            return;
        }

        List<RemoteServerManager.ServerInput> inputs = new ArrayList<>();
        for(ServerRequestBodyType entry : reqBody.servers()) {
            inputs.add((
                    entry == null
                    ? null
                    : new RemoteServerManager.ServerInput(entry.name(), entry.url(), entry.accessKey())
            ));
        }

        try {
            RemoteServerManager.ImportResult result = plugin.getRemoteServerManager().importServers(inputs);
            HashMap<String, Object> obj = new HashMap<>();
            obj.put("imported", result.imported());
            obj.put("skipped", result.skipped());
            obj.put("errors", result.errors());
            sendResponse(ctx, obj);
        } catch(IllegalArgumentException e) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, e.getMessage());
        } catch(StorageWriteException e) {
            sendStorageWriteError(ctx, e);
        }
    };

    public Handler exportServers = ctx -> {
        List<HashMap<String, String>> servers = new ArrayList<>();
        for(RemoteServer remote : plugin.getRemoteServerManager().getServers()) {
            HashMap<String, String> item = new HashMap<>();
            item.put("name", remote.name);
            item.put("url", remote.url);
            item.put("accessKey", remote.accessKey);
            servers.add(item);
        }

        HashMap<String, Object> obj = new HashMap<>();
        obj.put("servers", servers);
        sendResponse(ctx, obj);
    };

    private record ServerRequestBodyType(String name, String url, String accessKey) {
    }

    private record ImportRequestBodyType(List<ServerRequestBodyType> servers) {
    }
}
