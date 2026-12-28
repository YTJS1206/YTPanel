package net.ytpanel.event;

import cn.ytpanel.api.event.ExtensionEvent;
import net.ytpanel.extension.api.ExtensionAPI;

public class YTPanelChunkDirtyEvent extends YTPanelEvent {
    private final int chunkX;
    private final int chunkZ;

    public YTPanelChunkDirtyEvent(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    @Override
    public ExtensionEvent toAPIEvent(ExtensionAPI api) {
        throw new UnsupportedOperationException("YTPanelChunkDirtyEvent is not open to extension API.");
    }
}
