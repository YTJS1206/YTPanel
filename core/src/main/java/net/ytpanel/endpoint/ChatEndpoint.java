package net.ytpanel.endpoint;

import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsContext;
import net.ytpanel.YTPanel;
import net.ytpanel.event.EventManager;
import net.ytpanel.event.EventType;
import net.ytpanel.event.YTPanelPlayerChatEvent;
import net.ytpanel.utils.Utils;

import java.util.ArrayDeque;
import java.util.List;
import java.util.function.Consumer;

public class ChatEndpoint extends BaseEndpoint {
    private static final int MESSAGE_LIMIT = 3000;
    private static final int TEXT_LIMIT = 256;

    private static class ChatPacket<D> extends Packet<D> {
        public static final String INIT = "init";
        public static final String MESSAGE = "message";
        public static final String SEND = "send";
        public static final String CLEAR = "clear";

        public ChatPacket(String type, D data) {
            super(type, data);
        }
    }

    private record ChatMessage(long time, String name, String uuid, String text) {}

    private final Object messagesLock = new Object();
    private final ArrayDeque<ChatMessage> recentMessages = new ArrayDeque<>();
    private final Consumer<YTPanelPlayerChatEvent> chatListener;

    public ChatEndpoint(WsConfig ws, YTPanel plugin) {
        super(ws, plugin);

        chatListener = (YTPanelPlayerChatEvent event) -> {
            broadcastMessage(event.getTime(), event.getName(), event.getUUID(), event.getText());
        };

        EventManager.get().on(EventType.PLAYER_CHAT, chatListener);
    }

    @Override
    protected String getSocketPath(WsContext ctx) {
        return "/socket/chat";
    }

    @Override
    public void onConnect(WsContext ctx) {
        subscribe(ctx.session, ChatPacket.SEND, String.class, (msgCtx, text) -> sendChat(text));
        subscribe(ctx.session, ChatPacket.CLEAR, msgCtx -> clearMessages());

        List<ChatMessage> snapshot;
        synchronized(messagesLock) {
            snapshot = List.copyOf(recentMessages);
        }
        sendMessage(ctx.session, new ChatPacket<>(ChatPacket.INIT, snapshot));
    }

    @Override
    public void onShutdown() {
        EventManager.get().off(EventType.PLAYER_CHAT, chatListener);

        synchronized(messagesLock) {
            recentMessages.clear();
        }
    }

    private void sendChat(String input) {
        if(input == null) return;

        String text = Utils.base64ToString(input).strip();
        if(
            text.isEmpty()
            || text.contains("\n")
            || text.contains("\r")
            || text.length() > TEXT_LIMIT
        ) return;

        server.sendServerChat(text);
        broadcastMessage(System.currentTimeMillis(), "Server", null, text);
    }

    private void clearMessages() {
        synchronized(messagesLock) {
            recentMessages.clear();
        }
        broadcast(new ChatPacket<>(ChatPacket.CLEAR, null));
    }

    private void broadcastMessage(long time, String name, String uuid, String text) {
        ChatMessage message = new ChatMessage(time, name, uuid, Utils.stringToBase64(text));
        synchronized(messagesLock) {
            if(recentMessages.size() == MESSAGE_LIMIT) {
                recentMessages.removeFirst();
            }
            recentMessages.addLast(message);
        }
        broadcast(new ChatPacket<>(ChatPacket.MESSAGE, message));
    }
}
