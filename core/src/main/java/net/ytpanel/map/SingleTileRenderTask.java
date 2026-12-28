package net.ytpanel.map;

import net.ytpanel.YTPanel;
import net.ytpanel.common.YTPanelWorldRegion;
import net.ytpanel.utils.AnvilUtility;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SingleTileRenderTask implements Runnable {
    private final YTPanel plugin;
    private final MapRenderManager mapRenderManager;
    private final String saveName;
    private int chunkX;
    private int chunkZ;
    private final Tile tile;

    public SingleTileRenderTask(YTPanel plugin, String saveName, int chunkX, int chunkZ, Tile tile) {
        this.plugin = plugin;
        mapRenderManager = plugin.getMapRenderManager();
        this.saveName = saveName;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.tile = tile;
    }

    @Override
    public void run() {
        final byte[] bytes;
        try {
            bytes = TileCompressor.compressTile(tile).toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        mapRenderManager.submitRenderedTile(saveName, chunkX, chunkZ, bytes);
    }
}
