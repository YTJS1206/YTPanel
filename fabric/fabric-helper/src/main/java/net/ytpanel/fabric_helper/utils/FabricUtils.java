package net.ytpanel.fabric_helper.utils;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.ServerPropertiesHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.ytpanel.common.YTPanelDimension;
import net.ytpanel.event.EventManager;
import net.ytpanel.event.EventType;
import net.ytpanel.event.YTPanelChunkDirtyEvent;

import java.io.IOException;
import java.lang.reflect.Field;

public class FabricUtils {
    public static void setRuntimeHardcore(MinecraftDedicatedServer server, boolean enabled) throws IOException {
        // Update only the cached value; loading server.properties could apply another save's settings.
        String fieldName = FabricLoader.getInstance().getMappingResolver()
                .mapFieldName("intermediary", "net.minecraft.class_3806", "field_16838", "Z");
        try {
            Field hardcoreField = ServerPropertiesHandler.class.getDeclaredField(fieldName);
            hardcoreField.setAccessible(true);
            hardcoreField.setBoolean(server.getProperties(), enabled);
        } catch (ReflectiveOperationException e) {
            throw new IOException("Cannot update runtime hardcore setting", e);
        }
    }

    public static void emitDirtyChunk(World world, BlockPos pos) {
        if(world.getRegistryKey() != World.OVERWORLD) return;

        EventManager.get().emit(EventType.CHUNK_DIRTY, new YTPanelChunkDirtyEvent(pos.getX() >> 4, pos.getZ() >> 4));
    }

    /**
     * @return the server world of the dimension (overworld by default)
     */
    public static ServerWorld getWorldByDimension(MinecraftServer server, YTPanelDimension dimension) {
        switch(dimension) {
            case OVERWORLD -> { return server.getOverworld(); }
            case NETHER -> { return server.getWorld(ServerWorld.NETHER); }
            case THE_END -> { return server.getWorld(ServerWorld.END); }
        }
        return server.getOverworld();
    }
}
