package net.ytpanel.endpoint;

import io.javalin.http.HttpStatus;
import io.javalin.websocket.WsCloseContext;
import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsContext;
import net.ytpanel.YTPanel;
import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelInventoryType;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.event.EventManager;
import net.ytpanel.event.EventType;
import net.ytpanel.event.YTPanelPlayerInventoryChangeEvent;
import org.eclipse.jetty.websocket.api.Session;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Consumer;

public class InventoryEndpoint extends BaseEndpoint {
    private record InventoryUpdatePayload(
            String inventoryType,
            YTPanelInventory.YTPanelItemStack item
    ) {}

    private static class InventoryPacket<D> extends Packet<D> {
        public static final String INIT = "init";
        public static final String FETCH = "fetch";
        public static final String UPDATE = "update"; // client <- server

        public InventoryPacket(String type, D data) {
            super(type, data);
        }
    }

    private static final ConcurrentHashMap<String, Set<Session>> sessionsMap = new ConcurrentHashMap<>();

    // To avoid duplicated inventory listener from registering.
    // Guarded by `this` monitor; held listener reference is reused for off().
    private Consumer<YTPanelPlayerInventoryChangeEvent> inventoryChangeListener;

    public InventoryEndpoint(WsConfig ws, YTPanel plugin) {
        super(ws, plugin);
    }

    @Override
    protected String getSocketPath(WsContext ctx) {
        return "/socket/inventory/"+ ctx.pathParam("uuid");
    }

    @Override
    public void onConnect(WsContext ctx) {
        final String uuid = ctx.pathParam("uuid");
        if(uuid.isEmpty()) {
            sendErrorMessage(ctx, HttpStatus.UNAUTHORIZED);
            ctx.closeSession(1008, "Missing uuid.");
            return;
        }

        YTPanelPlayer player = server.getPlayer(uuid);
        if(player == null) {
            sendErrorMessage(ctx, HttpStatus.NOT_FOUND);
            ctx.closeSession(1008, "Player not found.");
            return;
        }

        Set<Session> sessions = sessionsMap.computeIfAbsent(uuid, k -> new CopyOnWriteArraySet<>());
        sessions.add(ctx.session);

        // Send initial inventory data
        ctx.send(new InventoryPacket<>(InventoryPacket.INIT, player.getInventory().serialize()));

        subscribe(ctx.session, InventoryPacket.FETCH, msgCtx -> {
            msgCtx.send(new InventoryPacket<>(InventoryPacket.INIT, player.getInventory().serialize()));
        });

        subscribe(ctx.session, InventoryPacket.UPDATE, InventoryUpdatePayload.class, (msgCtx, payload) -> {
            YTPanelInventoryType inventoryType = (
                payload == null
                ? null
                : YTPanelInventoryType.fromString(payload.inventoryType())
            );
            if(
                inventoryType == null
                || payload.item() == null
                || payload.item().slot() < 0
                || payload.item().slot() >= inventoryType.getSize()
            ) {
                sendErrorMessage(msgCtx, HttpStatus.BAD_REQUEST);
                return;
            }

            YTPanelPlayer currentPlayer = server.getPlayer(uuid);
            if(currentPlayer == null) {
                sendErrorMessage(msgCtx, HttpStatus.NOT_FOUND);
                return;
            }

            YTPanelInventory currentInventory = currentPlayer.getInventory();
            try {
                currentInventory.setItem(inventoryType, payload.item());
            } catch (Exception e) {
                sendErrorMessage(msgCtx, HttpStatus.BAD_REQUEST);
                return;
            }

            HashMap<String, Object> updatedData = currentInventory.serialize();
            if(updatedData != null) {
                sendToPlayerSessions(uuid, new InventoryPacket<>(InventoryPacket.UPDATE, updatedData));
            }
        });

        ensureInventoryListenerRegistered();
    }

    private synchronized void ensureInventoryListenerRegistered() {
        if(inventoryChangeListener != null) return;

        inventoryChangeListener = (YTPanelPlayerInventoryChangeEvent event) -> {
            final String targetUuid = event.getPlayer().getUUID();
            HashMap<String, Object> data = event.getInventory().serialize();
            sendToPlayerSessions(targetUuid, new InventoryPacket<>(InventoryPacket.UPDATE, data));
        };
        EventManager.get().on(EventType.PLAYER_INVENTORY_CHANGE, inventoryChangeListener);
    }

    private <D> void sendToPlayerSessions(String uuid, InventoryPacket<D> packet) {
        Set<Session> listenedSessions = sessionsMap.get(uuid);
        if(listenedSessions == null) return;

        for(Session session : listenedSessions) {
            if(!session.isOpen()) {
                listenedSessions.remove(session);
                continue;
            }
            sendMessage(session, packet);
        }
    }

    @Override
    public void onClose(WsCloseContext ctx) {
        final String uuid = ctx.pathParam("uuid");
        if(uuid.isEmpty()) return;

        sessionsMap.compute(uuid, (k, sessions) -> {
            if(sessions == null) return null;
            sessions.remove(ctx.session);
            return sessions.isEmpty() ? null : sessions;
        });
    }

    @Override
    public synchronized void onShutdown() {
        if(inventoryChangeListener != null) {
            EventManager.get().off(EventType.PLAYER_INVENTORY_CHANGE, inventoryChangeListener);
            inventoryChangeListener = null;
        }

        sessionsMap.clear();
    }
}
