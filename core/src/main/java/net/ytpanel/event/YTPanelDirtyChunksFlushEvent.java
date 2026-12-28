package net.ytpanel.event;

import cn.ytpanel.api.event.ExtensionEvent;
import net.ytpanel.extension.api.ExtensionAPI;

import java.util.Set;

public class YTPanelDirtyChunksFlushEvent extends YTPanelEvent {
    private final String saveName;
    private final Set<int[]> flushedChunks;

    public YTPanelDirtyChunksFlushEvent(String saveName, Set<int[]> flushedChunks) {
        this.saveName = saveName;
        this.flushedChunks = flushedChunks;
    }

    public String getSaveName() {
        return saveName;
    }

    public Set<int[]> getFlushedChunks() {
        return flushedChunks;
    }

    @Override
    public ExtensionEvent toAPIEvent(ExtensionAPI api) {
        throw new UnsupportedOperationException("YTPanelDirtyChunksFlushEvent is not open to extension API.");
    }
}
