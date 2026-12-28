package net.ytpanel.common;

import net.ytpanel.map.Tile;

import java.nio.file.Path;
import java.util.List;

public interface YTPanelWorldRegion {
    int REGION_SIZE = 32;

    Path getPath();
    /**
     * @apiNote DO NOT call this method in main thread
     */
    List<Tile> getChunkTiles();
}
