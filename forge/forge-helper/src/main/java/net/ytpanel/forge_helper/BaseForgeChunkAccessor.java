package net.ytpanel.forge_helper;

import net.minecraft.server.MinecraftServer;
import net.ytpanel.common.YTPanelChunkAccessor;
import net.ytpanel.map.Tile;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public abstract class BaseForgeChunkAccessor implements YTPanelChunkAccessor {
    protected final MinecraftServer server;

    public BaseForgeChunkAccessor(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public Tile readLiveTile(int chunkX, int chunkZ) {
        try {
            Future<Tile> future = server.submit(() -> readOnMainThread(chunkX, chunkZ));
            return future.get(SYNC_CALL_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            return null;
        }
    }

    abstract protected Tile readOnMainThread(int chunkX, int chunkZ);
}
