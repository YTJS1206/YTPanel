package net.ytpanel.remote;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.ytpanel.YTPanel;
import net.ytpanel.exception.StorageWriteException;
import net.ytpanel.storage.Storage;
import net.ytpanel.storage.StorageKey;
import net.ytpanel.utils.Utils;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class RemoteServerManager {
    public static final String SERVER_COOKIE = "ytpanel-server";
    public static final String SERVER_QUERY_PARAM = "server";
    public static final String LOCAL_SERVER_ID = "local";

    private static final long STATUS_CACHE_TTL_MS = 5000L;
    private static final long STATUS_WAIT_MS = 4000L;
    private static final long AUTH_FAILURE_COOLDOWN_MS = 180_000L;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration LOGIN_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration PROBE_TIMEOUT = Duration.ofSeconds(3);
    private static final int MAX_IMPORT_COUNT = 256;
    private static final int MAX_NAME_LENGTH = 64;
    private static final int MAX_URL_LENGTH = 2048;
    private static final int MAX_ACCESS_KEY_LENGTH = 1024;

    private final Gson gson = new Gson();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .version(HttpClient.Version.HTTP_1_1)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    private final Map<String, RemoteSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, AuthFailure> authFailures = new ConcurrentHashMap<>();
    private final Map<String, Object> loginLocks = new ConcurrentHashMap<>();
    private final Map<String, CachedStatus> statusCache = new ConcurrentHashMap<>();
    private final ExecutorService statusExecutor = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "ytpanel-remote-status");
        thread.setDaemon(true);
        return thread;
    });

    private volatile List<RemoteServer> servers;

    public RemoteServerManager() {
        ServersConfiguration stored = Storage.get().getStoredData(StorageKey.SERVERS);
        List<RemoteServer> loaded = new ArrayList<>();
        if(stored != null && stored.servers != null) {
            for(RemoteServer server : stored.servers) {
                if(isUsable(server)) loaded.add(server);
            }
        }
        servers = List.copyOf(loaded);
    }

    private static boolean isUsable(RemoteServer server) {
        return server != null
                && server.id != null && !server.id.isBlank()
                && !LOCAL_SERVER_ID.equals(server.id)
                && server.name != null && !server.name.isBlank()
                && server.url != null && !server.url.isBlank()
                && server.accessKey != null && !server.accessKey.isBlank();
    }

    public List<RemoteServer> getServers() {
        return new ArrayList<>(servers);
    }

    public RemoteServer getServer(String id) {
        if(id == null || id.isBlank()) return null;

        for(RemoteServer server : servers) {
            if(id.equals(server.id)) return server;
        }
        return null;
    }

    public HttpClient getHttpClient() {
        return httpClient;
    }

    public synchronized RemoteServer addServer(String name, String url, String accessKey) throws RemoteServerException, StorageWriteException {
        String normalizedName = requireName(name);
        String normalizedUrl = requireUrl(url);
        requireAccessKey(accessKey);
        if(findByUrl(normalizedUrl) != null) {
            throw new RemoteServerException(409, "A server with this address already exists.");
        }

        RemoteServer server = new RemoteServer(generateId(), normalizedName, normalizedUrl, accessKey);
        List<RemoteServer> next = new ArrayList<>(servers);
        next.add(server);
        save(next);
        invalidateStatus(server.id);
        return server;
    }

    public synchronized void updateServer(String id, String name, String url, String accessKey) throws RemoteServerException, StorageWriteException {
        RemoteServer existing = requireServer(id);
        Object lock = loginLocks.computeIfAbsent(id, key -> new Object());

        synchronized(lock) {
            existing = requireServer(id);
            String normalizedName = requireName(name);
            String normalizedUrl = requireUrl(url);
            RemoteServer sameUrl = findByUrl(normalizedUrl);
            if(sameUrl != null && !sameUrl.id.equals(id)) {
                throw new RemoteServerException(409, "A server with this address already exists.");
            }

            String nextAccessKey = (
                    accessKey == null || accessKey.isBlank()
                    ? existing.accessKey
                    : accessKey
            );
            requireAccessKey(nextAccessKey);

            List<RemoteServer> next = new ArrayList<>(servers);
            int index = next.indexOf(existing);
            next.set(index, new RemoteServer(id, normalizedName, normalizedUrl, nextAccessKey));
            save(next);
            sessions.remove(id);
            authFailures.remove(id);
        }
        invalidateStatus(id);
    }

    public synchronized void deleteServer(String id) throws RemoteServerException, StorageWriteException {
        RemoteServer existing = requireServer(id);
        Object lock = loginLocks.computeIfAbsent(id, key -> new Object());
        synchronized(lock) {
            existing = requireServer(id);
            List<RemoteServer> next = new ArrayList<>(servers);
            next.remove(existing);
            save(next);
            sessions.remove(id);
            authFailures.remove(id);
        }
        invalidateStatus(id);
    }

    public synchronized ImportResult importServers(List<ServerInput> inputs) throws StorageWriteException {
        if(inputs == null) {
            throw new IllegalArgumentException("Server list is missing.");
        }
        if(inputs.size() > MAX_IMPORT_COUNT) {
            throw new IllegalArgumentException("Too many servers to import.");
        }

        List<RemoteServer> next = new ArrayList<>(servers);
        Set<String> knownUrls = new HashSet<>();
        for(RemoteServer server : next) knownUrls.add(server.url);

        int imported = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        List<String> importedIds = new ArrayList<>();
        for(int i = 0; i < inputs.size(); i++) {
            ServerInput input = inputs.get(i);
            try {
                if(input == null) throw new RemoteServerException(400, "Entry is empty.");
                String url = requireUrl(input.url());
                if(knownUrls.contains(url)) throw new RemoteServerException(409, "A server with this address already exists.");
                requireAccessKey(input.accessKey());

                String name = (
                        input.name() == null || input.name().isBlank()
                        ? defaultName(url)
                        : requireName(input.name())
                );
                RemoteServer server = new RemoteServer(generateId(next), name, url, input.accessKey());
                next.add(server);
                knownUrls.add(url);
                importedIds.add(server.id);
                imported++;
            } catch(RemoteServerException e) {
                skipped++;
                errors.add("#"+ (i + 1) +": "+ e.getMessage());
            }
        }

        if(imported > 0) {
            save(next);
            for(String id : importedIds) invalidateStatus(id);
        }
        return new ImportResult(imported, skipped, List.copyOf(errors));
    }

    public List<ServerStatus> getStatuses() {
        List<RemoteServer> snapshot = getServers();
        List<CompletableFuture<ServerStatus>> futures = new ArrayList<>();
        for(RemoteServer server : snapshot) {
            futures.add(CompletableFuture.supplyAsync(() -> getStatus(server), statusExecutor));
        }

        List<ServerStatus> result = new ArrayList<>();
        for(int i = 0; i < snapshot.size(); i++) {
            RemoteServer server = snapshot.get(i);
            CompletableFuture<ServerStatus> future = futures.get(i);
            try {
                result.add(future.get(STATUS_WAIT_MS, TimeUnit.MILLISECONDS));
            } catch(TimeoutException e) {
                future.cancel(true);
                result.add(new ServerStatus(server.id, false, "The connection timed out."));
            } catch(Exception e) {
                future.cancel(true);
                result.add(new ServerStatus(server.id, false, "Status check failed."));
            }
        }
        return result;
    }

    private ServerStatus getStatus(RemoteServer server) {
        long now = System.currentTimeMillis();
        CachedStatus cached = statusCache.get(server.id);
        if(cached != null && now - cached.timestamp() < STATUS_CACHE_TTL_MS) {
            return new ServerStatus(server.id, cached.online(), cached.error());
        }

        ServerStatus status = probe(server);
        statusCache.put(server.id, new CachedStatus(status.online(), status.error(), System.currentTimeMillis()));
        return status;
    }

    private ServerStatus probe(RemoteServer server) {
        try {
            String token = ensureToken(server.id);
            HttpResponse<Void> response = httpClient.send(versionRequest(server, token), HttpResponse.BodyHandlers.discarding());
            if(response.statusCode() == 401) {
                invalidateToken(server.id, token);
                token = ensureToken(server.id);
                response = httpClient.send(versionRequest(server, token), HttpResponse.BodyHandlers.discarding());
                if(response.statusCode() == 401) {
                    invalidateToken(server.id, token);
                    return new ServerStatus(server.id, false, "The remote server rejected the panel credentials.");
                }
            }
            if(response.statusCode() == 200) return new ServerStatus(server.id, true, null);
            return new ServerStatus(server.id, false, "The remote server responded with HTTP "+ response.statusCode() +".");
        } catch(RemoteServerException e) {
            return new ServerStatus(server.id, false, e.getMessage());
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ServerStatus(server.id, false, "Status check was interrupted.");
        } catch(IOException e) {
            return new ServerStatus(server.id, false, connectionError(e));
        }
    }

    private HttpRequest versionRequest(RemoteServer server, String token) {
        return HttpRequest.newBuilder(URI.create(server.url + "/api/version"))
                .timeout(PROBE_TIMEOUT)
                .header("Cookie", "token="+ token)
                .header("User-Agent", "YTPanel/"+ YTPanel.VERSION)
                .GET()
                .build();
    }

    public String ensureToken(String id) throws RemoteServerException {
        RemoteSession current = sessions.get(id);
        if(current != null) return current.token();
        requireNoRecentAuthFailure(id);

        RemoteServer server = requireServer(id);
        Object lock = loginLocks.computeIfAbsent(id, key -> new Object());
        synchronized(lock) {
            current = sessions.get(id);
            if(current != null) return current.token();
            requireNoRecentAuthFailure(id);

            server = requireServer(id);
            String token;
            try {
                token = login(server);
            } catch(RemoteServerException e) {
                if(
                    e.getStatus() == 401
                    || e.getStatus() == 403
                    || e.getStatus() == 429
                ) {
                    authFailures.put(id, new AuthFailure(e.getMessage(), System.currentTimeMillis()));
                }
                throw e;
            }
            authFailures.remove(id);
            sessions.put(id, new RemoteSession(token));
            return token;
        }
    }

    public void invalidateToken(String id, String expectedToken) {
        if(expectedToken == null) {
            sessions.remove(id);
            return;
        }
        sessions.computeIfPresent(id, (key, session) -> (
                Objects.equals(expectedToken, session.token())
                ? null
                : session
        ));
    }

    /**
     * Opens a WebSocket to the selected remote server after authenticating the hub with its access key.
     */
    public WebSocketTarget getWebSocketTarget(String id, String socketPath, String queryString) throws RemoteServerException {
        RemoteServer server = requireServer(id);
        String token = ensureToken(id);
        String query = removeQueryParam(queryString, SERVER_QUERY_PARAM);
        String base = server.url.replaceFirst("(?i)^http", "ws");
        String target = base + socketPath + (
                query == null || query.isEmpty()
                ? ""
                : "?" + query
        );
        try {
            return new WebSocketTarget(URI.create(target), token);
        } catch(IllegalArgumentException e) {
            throw new RemoteServerException(502, "The remote WebSocket address is invalid.");
        }
    }

    public void shutdown() {
        statusExecutor.shutdownNow();
        sessions.clear();
        authFailures.clear();
        statusCache.clear();
    }

    private String login(RemoteServer server) throws RemoteServerException {
        String body = gson.toJson(Map.of("accessKey", server.accessKey));
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(URI.create(server.url + "/api/auth"))
                    .timeout(LOGIN_TIMEOUT)
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "YTPanel/"+ YTPanel.VERSION)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
        } catch(IllegalArgumentException e) {
            throw new RemoteServerException(502, "The remote server address is invalid.");
        }

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if(response.statusCode() != 200) {
                String message;
                if(response.statusCode() == 400 || response.statusCode() == 401) {
                    message = "The access key of the remote server is invalid.";
                } else {
                    message = extractErrorMessage(response.body());
                }
                int status = (
                        response.statusCode() == 400 || response.statusCode() == 401
                        ? 401
                        : response.statusCode()
                );
                throw new RemoteServerException(status, message);
            }

            String token = extractTokenCookie(response.headers().allValues("Set-Cookie"));
            if(token == null) {
                throw new RemoteServerException(502, "The remote server did not return a session token.");
            }
            return token;
        } catch(IOException e) {
            throw new RemoteServerException(502, connectionError(e));
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RemoteServerException(502, "The connection to the remote server was interrupted.");
        }
    }

    private static String extractTokenCookie(List<String> setCookies) {
        for(String header : setCookies) {
            for(String part : header.split(";")) {
                String trimmed = part.trim();
                if(trimmed.startsWith("token=")) {
                    String token = trimmed.substring("token=".length());
                    if(!token.isEmpty()) return token;
                }
            }
        }
        return null;
    }

    private static String extractErrorMessage(String body) {
        if(body != null && !body.isBlank()) {
            try {
                JsonElement element = JsonParser.parseString(body);
                if(element.isJsonObject()) {
                    JsonElement error = element.getAsJsonObject().get("error");
                    if(error != null && error.isJsonPrimitive() && !error.getAsString().isBlank()) {
                        return error.getAsString();
                    }
                }
            } catch(JsonSyntaxException | IllegalStateException e) {
                // Fall back to a bounded raw response below.
            }
            String trimmed = body.trim();
            return trimmed.length() > 200 ? trimmed.substring(0, 200) : trimmed;
        }
        return "The remote server rejected the request.";
    }

    private static String connectionError(IOException e) {
        String message = e.getMessage();
        if(message == null || message.isBlank()) message = e.getClass().getSimpleName();
        return message.length() > 200 ? message.substring(0, 200) : message;
    }

    private void requireNoRecentAuthFailure(String id) throws RemoteServerException {
        AuthFailure failure = authFailures.get(id);
        if(failure == null) return;
        if(System.currentTimeMillis() - failure.timestamp() < AUTH_FAILURE_COOLDOWN_MS) {
            throw new RemoteServerException(502, failure.message());
        }
        authFailures.remove(id, failure);
    }

    private RemoteServer requireServer(String id) throws RemoteServerException {
        RemoteServer server = getServer(id);
        if(server == null) throw new RemoteServerException(404, "Server not found.");
        return server;
    }

    private RemoteServer findByUrl(String url) {
        for(RemoteServer server : servers) {
            if(url.equals(server.url)) return server;
        }
        return null;
    }

    private String generateId() {
        while(true) {
            String id = Utils.generateRandomHex(4);
            if(!LOCAL_SERVER_ID.equals(id) && getServer(id) == null) return id;
        }
    }

    private static String generateId(List<RemoteServer> existing) {
        while(true) {
            String id = Utils.generateRandomHex(4);
            if(LOCAL_SERVER_ID.equals(id)) continue;
            boolean used = false;
            for(RemoteServer server : existing) {
                if(id.equals(server.id)) {
                    used = true;
                    break;
                }
            }
            if(!used) return id;
        }
    }

    private void save(List<RemoteServer> next) throws StorageWriteException {
        ServersConfiguration configuration = new ServersConfiguration();
        configuration.servers = next;
        Storage.get().setStoredData(StorageKey.SERVERS, configuration);
        servers = List.copyOf(next);
    }

    private void invalidateStatus(String id) {
        if(id != null) statusCache.remove(id);
    }

    private static String requireName(String name) throws RemoteServerException {
        if(name == null || name.isBlank()) {
            throw new RemoteServerException(400, "Server name is missing.");
        }
        String trimmed = name.trim();
        if(trimmed.length() > MAX_NAME_LENGTH) {
            throw new RemoteServerException(400, "Server name is too long.");
        }
        return trimmed;
    }

    private static String requireUrl(String url) throws RemoteServerException {
        try {
            return normalizeUrl(url);
        } catch(IllegalArgumentException e) {
            throw new RemoteServerException(400, e.getMessage());
        }
    }

    private static void requireAccessKey(String accessKey) throws RemoteServerException {
        if(accessKey == null || accessKey.isBlank()) {
            throw new RemoteServerException(400, "Access key is missing.");
        }
        if(accessKey.length() > MAX_ACCESS_KEY_LENGTH) {
            throw new RemoteServerException(400, "Access key is too long.");
        }
    }

    public static String normalizeUrl(String url) {
        if(url == null || url.isBlank()) throw new IllegalArgumentException("Server address is missing.");
        String trimmed = url.trim();
        if(trimmed.length() > MAX_URL_LENGTH) throw new IllegalArgumentException("Server address is too long.");
        if(!trimmed.matches("(?i)^https?://.*")) {
            if(trimmed.contains("://")) {
                throw new IllegalArgumentException("Only http:// and https:// addresses are supported.");
            }
            trimmed = "http://"+ trimmed;
        }

        URI uri;
        try {
            uri = new URI(trimmed);
        } catch(URISyntaxException e) {
            throw new IllegalArgumentException("Server address is invalid.");
        }

        String scheme = uri.getScheme();
        if(scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("Only http:// and https:// addresses are supported.");
        }
        if(uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException("The server address has no host.");
        }
        if(uri.getRawUserInfo() != null) {
            throw new IllegalArgumentException("The server address must not contain credentials.");
        }
        if(uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("The server address must not contain a query or fragment.");
        }

        String path = uri.getRawPath() == null ? "" : uri.getRawPath();
        while(path.endsWith("/")) path = path.substring(0, path.length() - 1);

        return scheme.toLowerCase(Locale.ROOT) +"://"+ uri.getRawAuthority().toLowerCase(Locale.ROOT) + path;
    }

    private static String defaultName(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if(host == null || host.isBlank()) host = uri.getRawAuthority();
            if(host != null && !host.isBlank()) {
                return host.length() > MAX_NAME_LENGTH ? host.substring(0, MAX_NAME_LENGTH) : host;
            }
        } catch(IllegalArgumentException e) {
            // Use the generic fallback below.
        }
        return "Remote server";
    }

    public static String resolveServerId(String queryValue, String headerValue, String cookieValue) {
        String selected = firstNonBlank(queryValue, headerValue, cookieValue);
        if(selected == null || LOCAL_SERVER_ID.equals(selected)) return null;
        return selected;
    }

    private static String firstNonBlank(String... values) {
        for(String value : values) {
            if(value != null && !value.isBlank()) return value.trim();
        }
        return null;
    }

    public static String removeQueryParam(String query, String name) {
        if(query == null || query.isEmpty()) return query;

        List<String> kept = new ArrayList<>();
        for(String part : query.split("&")) {
            String key = part;
            int separator = part.indexOf('=');
            if(separator >= 0) key = part.substring(0, separator);
            if(!key.equals(name)) kept.add(part);
        }
        return String.join("&", kept);
    }

    public record ServerInput(String name, String url, String accessKey) {
    }

    public record ImportResult(int imported, int skipped, List<String> errors) {
    }

    public record ServerStatus(String id, boolean online, String error) {
    }

    public record WebSocketTarget(URI uri, String token) {
    }

    private record RemoteSession(String token) {
    }

    private record AuthFailure(String message, long timestamp) {
    }

    private record CachedStatus(boolean online, String error, long timestamp) {
    }
}
