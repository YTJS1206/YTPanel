package net.ytpanel.controller;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import net.ytpanel.YTPanel;
import net.ytpanel.remote.RemoteServer;
import net.ytpanel.remote.RemoteServerException;
import net.ytpanel.remote.RemoteServerManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Locale;

/**
 * Forwards panel API, asset and file requests to the remote server selected by the browser.
 * Authentication stays on the hub: the browser only holds the hub session cookie.
 */
public class RemoteProxyController extends BaseController {
    private static final String SERVER_HEADER = "X-YTPanel-Server";
    private static final List<String> FORWARDED_REQUEST_HEADERS = List.of(
            "Accept",
            "Accept-Language",
            "Content-Type",
            "Range",
            "If-None-Match",
            "If-Modified-Since",
            "If-Match",
            "If-Unmodified-Since"
    );
    private static final List<String> FORWARDED_RESPONSE_HEADERS = List.of(
            "Content-Type",
            "Content-Disposition",
            "Content-Range",
            "Accept-Ranges",
            "Cache-Control",
            "ETag",
            "Last-Modified",
            "Content-Length",
            "Content-Encoding"
    );

    public RemoteProxyController(YTPanel plugin) {
        super(plugin);
    }

    public Handler proxy = ctx -> {
        if(ctx.req().getMethod().equalsIgnoreCase("OPTIONS")) return;

        String path = ctx.path();
        if(!isProxyablePath(path) || isLocalOnlyApiPath(path)) return;

        String serverId = RemoteServerManager.resolveServerId(
                ctx.queryParam(RemoteServerManager.SERVER_QUERY_PARAM),
                ctx.header(SERVER_HEADER),
                ctx.cookie(RemoteServerManager.SERVER_COOKIE)
        );
        if(serverId == null) return;

        RemoteServer remote = plugin.getRemoteServerManager().getServer(serverId);
        if(remote == null) {
            sendResponse(ctx, HttpStatus.NOT_FOUND, "Server not found.");
            ctx.skipRemainingHandlers();
            return;
        }

        String query = RemoteServerManager.removeQueryParam(ctx.queryString(), RemoteServerManager.SERVER_QUERY_PARAM);
        String target = remote.url + path + (
                query == null || query.isEmpty()
                ? ""
                : "?" + query
        );

        try {
            forward(ctx, serverId, target);
        } catch(RemoteServerException e) {
            sendResponse(ctx, HttpStatus.BAD_GATEWAY, e.getMessage());
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            sendResponse(ctx, HttpStatus.BAD_GATEWAY, "The request to the remote server was interrupted.");
        } catch(IOException | IllegalArgumentException | UncheckedIOException e) {
            String message = e.getMessage();
            sendResponse(ctx, HttpStatus.BAD_GATEWAY, message == null || message.isBlank() ? "Cannot reach the remote server." : message);
        }
        ctx.skipRemainingHandlers();
    };

    private void forward(Context ctx, String serverId, String target) throws RemoteServerException, IOException, InterruptedException {
        String token = plugin.getRemoteServerManager().ensureToken(serverId);
        HttpResponse<InputStream> response = plugin.getRemoteServerManager().getHttpClient().send(
                buildRequest(ctx, target, token),
                HttpResponse.BodyHandlers.ofInputStream()
        );

        if(response.statusCode() == 401) {
            response.body().close();
            plugin.getRemoteServerManager().invalidateToken(serverId, token);

            // Replaying a request whose body already went to the remote server is not possible.
            if(!hasRequestBody(ctx)) {
                token = plugin.getRemoteServerManager().ensureToken(serverId);
                response = plugin.getRemoteServerManager().getHttpClient().send(
                        buildRequest(ctx, target, token),
                        HttpResponse.BodyHandlers.ofInputStream()
                );
            }

            if(response.statusCode() == 401) {
                response.body().close();
                plugin.getRemoteServerManager().invalidateToken(serverId, token);
                sendResponse(ctx, HttpStatus.BAD_GATEWAY, "The remote server rejected the panel credentials.");
                return;
            }
        }

        relayResponse(ctx, response);
    }

    private HttpRequest buildRequest(Context ctx, String target, String token) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(target));
        builder.header("Cookie", "token="+ token);
        builder.header("User-Agent", "YTPanel/"+ YTPanel.VERSION);
        for(String header : FORWARDED_REQUEST_HEADERS) {
            String value = ctx.header(header);
            if(value != null) builder.header(header, value);
        }

        String method = ctx.req().getMethod().toUpperCase(Locale.ROOT);
        builder.method(method, createBodyPublisher(ctx, method));
        return builder.build();
    }

    private HttpRequest.BodyPublisher createBodyPublisher(Context ctx, String method) {
        if(
            method.equals("GET")
            || method.equals("HEAD")
            || method.equals("OPTIONS")
            || method.equals("TRACE")
        ) {
            return HttpRequest.BodyPublishers.noBody();
        }

        long contentLength = ctx.req().getContentLengthLong();
        if(contentLength == 0) return HttpRequest.BodyPublishers.noBody();

        HttpRequest.BodyPublisher streamed = HttpRequest.BodyPublishers.ofInputStream(() -> {
            try {
                return ctx.req().getInputStream();
            } catch(IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        return (
                contentLength > 0
                ? HttpRequest.BodyPublishers.fromPublisher(streamed, contentLength)
                : streamed
        );
    }

    private void relayResponse(Context ctx, HttpResponse<InputStream> response) {
        ctx.status(response.statusCode());
        for(String header : FORWARDED_RESPONSE_HEADERS) {
            response.headers().firstValue(header).ifPresent(value -> ctx.header(header, value));
        }
        String vary = response.headers().firstValue("Vary").orElse(null);
        if(vary == null || vary.isBlank()) {
            ctx.header("Vary", "Cookie");
        } else if(!vary.toLowerCase(Locale.ROOT).contains("cookie")) {
            ctx.header("Vary", vary +", Cookie");
        }

        int status = response.statusCode();
        InputStream body = response.body();
        if(
            ctx.req().getMethod().equalsIgnoreCase("HEAD")
            || status == 204
            || status == 304
        ) {
            try(InputStream ignored = body) {
                //
            } catch(IOException ignored) {
                //
            }
            return;
        }
        ctx.result(body);
    }

    private boolean hasRequestBody(Context ctx) {
        return ctx.req().getContentLengthLong() > 0
                || ctx.req().getHeader("Transfer-Encoding") != null;
    }

    private static boolean isProxyablePath(String path) {
        return path.startsWith("/api/")
                || path.startsWith("/assets/")
                || path.startsWith("/file/");
    }

    private static boolean isLocalOnlyApiPath(String path) {
        return path.equals("/api/auth")
                || path.equals("/api/auth/")
                || path.equals("/api/auth/check")
                || path.equals("/api/auth/logout")
                || path.equals("/api/auth/oidc/login")
                || path.equals("/api/auth/oidc/callback")
                || path.equals("/api/auth/oidc/bind-user")
                || path.equals("/api/servers")
                || path.startsWith("/api/servers/");
    }
}
