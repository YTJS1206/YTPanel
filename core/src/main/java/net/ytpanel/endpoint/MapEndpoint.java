package net.ytpanel.endpoint;

import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsContext;
import net.ytpanel.YTPanel;
import net.ytpanel.event.EventManager;
import net.ytpanel.event.EventType;
import net.ytpanel.event.YTPanelDirtyChunksFlushEvent;

import java.util.function.Consumer;

public class MapEndpoint extends BaseEndpoint {
    private static class MapPacket<D> extends Packet<D> {
        public static final String CHUNKS_FLUSHED = "chunks-flush";

        public MapPacket(String type, D data) {
            super(type, data);
        }
    }

    private final Consumer<YTPanelDirtyChunksFlushEvent> dirtyChunksFlushedListener;

    public MapEndpoint(WsConfig ws, YTPanel plugin) {
        super(ws, plugin);

        dirtyChunksFlushedListener = (YTPanelDirtyChunksFlushEvent event) -> {
            broadcast(new MapPacket<>(MapPacket.CHUNKS_FLUSHED, event));
        };

        EventManager.get().on(EventType.DIRTY_CHUNKS_FLUSH, dirtyChunksFlushedListener);
    }

    @Override
    protected String getSocketPath(WsContext ctx) {
        return "/socket/map";
    }

    @Override
    public void onShutdown() {
        EventManager.get().off(EventType.DIRTY_CHUNKS_FLUSH, dirtyChunksFlushedListener);
    }
}
