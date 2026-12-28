package net.ytpanel.fabric_helper_unmapped.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.ytpanel.common.YTPanelDimension;
import net.ytpanel.event.EventManager;
import net.ytpanel.event.EventType;
import net.ytpanel.event.YTPanelChunkDirtyEvent;

public class FabricUtils {
    public static void emitDirtyChunk(ServerLevel world, BlockPos pos) {
        if(world.dimension() != Level.OVERWORLD) return;

        EventManager.get().emit(EventType.CHUNK_DIRTY, new YTPanelChunkDirtyEvent(pos.getX() >> 4, pos.getZ() >> 4));
    }

    /**
     * @return the server level of the dimension (overworld by default)
     */
    public static ServerLevel getLevelByDimension(MinecraftServer server, YTPanelDimension dimension) {
        switch(dimension) {
            case OVERWORLD -> { return server.overworld(); }
            case NETHER -> { return server.getLevel(ServerLevel.NETHER); }
            case THE_END -> { return server.getLevel(ServerLevel.END); }
        }
        return server.overworld();
    }
}
