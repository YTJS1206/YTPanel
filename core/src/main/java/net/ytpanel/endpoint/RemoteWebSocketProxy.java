package net.ytpanel.endpoint;

import org.eclipse.jetty.websocket.api.Callback;
import org.eclipse.jetty.websocket.api.Session;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Relays messages between a panel WebSocket client and the remote server it selected.
 */
final class RemoteWebSocketProxy {
    private final Session clientSession;
    private final Consumer<String> clientSender;
    private final AtomicBoolean closed = new AtomicBoolean();
    private final Object sendLock = new Object();
    private final CompletableFuture<WebSocket> connection;
    private volatile WebSocket socket;
    private CompletableFuture<WebSocket> sendChain = CompletableFuture.completedFuture(null);

    RemoteWebSocketProxy(HttpClient httpClient, URI uri, String token, Session clientSession, Consumer<String> clientSender) {
        this.clientSession = clientSession;
        this.clientSender = clientSender;

        CompletableFuture<WebSocket> started;
        try {
            started = httpClient.newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .header("Cookie", "token="+ token)
                    .buildAsync(uri, new Listener());
        } catch(RuntimeException e) {
            started = CompletableFuture.failedFuture(e);
        }

        connection = started;
        connection.whenComplete((webSocket, error) -> {
            if(error != null) {
                closeClient(1011, "Cannot connect to the remote server.");
            } else if(closed.get()) {
                try {
                    webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Client disconnected.").exceptionally(e -> null);
                } catch(Throwable ignored) {
                    //
                }
            }
        });
    }

    void send(String message) {
        if(closed.get()) return;

        synchronized(sendLock) {
            sendChain = sendChain
                    .handle((webSocket, error) -> null)
                    .thenCompose(ignored -> {
                        WebSocket current = socket;
                        if(current == null) return CompletableFuture.<WebSocket>completedFuture(null);
                        return current.sendText(message, true);
                    });
        }
    }

    void close() {
        if(!closed.compareAndSet(false, true)) return;

        WebSocket current = socket;
        if(current != null) {
            try {
                current.sendClose(WebSocket.NORMAL_CLOSURE, "Client disconnected.").exceptionally(error -> null);
            } catch(Throwable ignored) {
                //
            }
        }
    }

    private void closeClient(int code, String reason) {
        if(!closed.compareAndSet(false, true)) return;

        int closeCode = code;
        if(closeCode < 1000 || closeCode > 4999 || closeCode == 1005 || closeCode == 1006 || closeCode == 1015) {
            closeCode = 1011;
        }
        String closeReason = reason == null ? "" : reason;
        if(closeReason.length() > 100) closeReason = closeReason.substring(0, 100);

        try {
            clientSession.close(closeCode, closeReason, Callback.NOOP);
        } catch(Throwable ignored) {
            //
        }
    }

    private final class Listener implements WebSocket.Listener {
        private final StringBuilder text = new StringBuilder();

        @Override
        public void onOpen(WebSocket webSocket) {
            socket = webSocket;
            webSocket.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            text.append(data);
            if(last) {
                String message = text.toString();
                text.setLength(0);
                if(clientSession.isOpen()) clientSender.accept(message);
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
            webSocket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            closeClient(statusCode, reason);
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            closeClient(1011, "Remote connection error.");
        }
    }
}
