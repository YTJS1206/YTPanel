package net.ytpanel.fabric_helper_unmapped;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.ytpanel.common.YTPanelWorldRegion;
import net.ytpanel.map.Tile;

import java.io.DataInputStream;
import java.nio.file.Path;

public abstract class BaseFabricWorldRegion implements YTPanelWorldRegion {
    protected final MinecraftServer server;
    protected final String saveName;
    protected final Path regionPath;

    public BaseFabricWorldRegion(MinecraftServer server, String saveName, Path regionPath) {
        this.server = server;
        this.saveName = saveName;

        if(!regionPath.toString().endsWith(".mca")) {
            throw new IllegalArgumentException("Region file extension must be .mca");
        }
        this.regionPath = regionPath;
    }

    @Override
    public Path getPath() {
        return regionPath;
    }

    abstract protected Tile readTile(int chunkX, int chunkZ, DataInputStream stream);
    abstract protected Tile.Section readTileSection(CompoundTag sectionNbt);
}
