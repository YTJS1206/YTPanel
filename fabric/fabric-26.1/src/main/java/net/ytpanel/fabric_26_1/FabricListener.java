package net.ytpanel.fabric_26_1;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayerPosition;
import net.ytpanel.event.*;
import net.ytpanel.fabric_helper_unmapped.BaseFabricListener;
import net.ytpanel.fabric_helper_unmapped.event.PlayerGameModeChangeEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FabricListener extends BaseFabricListener {
    private final Set<UUID> playersInPortal = new HashSet<>();

    public FabricListener() {
        ServerLifecycleEvents.SERVER_STARTED.register(this::registerListeners);
    }

    private void registerListeners(MinecraftServer server) {
        ServerPlayerEvents.JOIN.register(player -> {
            FabricPlayer wrapped = new FabricPlayer(player, server);
            seedPlayerPosition(player.getUUID(), wrapped.getPosition());
            EventManager.get().emit(EventType.PLAYER_JOIN, new YTPanelPlayerJoinEvent(wrapped));
        });

        ServerPlayerEvents.LEAVE.register(player -> {
            removePlayerPosition(player.getUUID());
            playersInPortal.remove(player.getUUID());
            EventManager.get().emit(EventType.PLAYER_LEAVE, new YTPanelPlayerLeaveEvent(new FabricPlayer(player, server)));
        });

        PlayerGameModeChangeEvent.EVENT.register(((player, gamemode) -> {
            YTPanelGameMode ytpanelGamemode;
            switch(gamemode) {
                case ADVENTURE -> ytpanelGamemode = YTPanelGameMode.ADVENTURE;
                case SURVIVAL -> ytpanelGamemode = YTPanelGameMode.SURVIVAL;
                case CREATIVE -> ytpanelGamemode = YTPanelGameMode.CREATIVE;
                case SPECTATOR -> ytpanelGamemode = YTPanelGameMode.SPECTATOR;
                default -> ytpanelGamemode = null;
            }
            EventManager.get().emit(EventType.PLAYER_GAMEMODE_CHANGE, new YTPanelPlayerGameModeChangeEvent(new FabricPlayer(player, server), ytpanelGamemode));
        }));

        ServerTickEvents.END_SERVER_TICK.register(tickServer -> {
            String overworldSave = getOverworldSaveName(tickServer);
            for(var player : tickServer.getPlayerList().getPlayers()) {
                UUID uuid = player.getUUID();
                String save = player.level().dimension() == Level.OVERWORLD ? overworldSave : null;
                YTPanelPlayerPosition position = trackPlayerPosition(uuid, player.getX(), player.getY(), player.getZ(), save);

                if(player.portalProcess != null) playersInPortal.add(uuid);
                else playersInPortal.remove(uuid);

                if(position == null) continue;

                EventManager.get().emit(EventType.PLAYER_MOVE, new YTPanelPlayerMoveEvent(new FabricPlayer(player, tickServer), position));
            }
        });

        ServerChunkEvents.CHUNK_LOAD.register((world, chunk, generated) -> {
            if(!generated) return;
            if(world.dimension() != Level.OVERWORLD) return;

            ChunkPos pos = chunk.getPos();
            EventManager.get().emit(EventType.CHUNK_DIRTY, new YTPanelChunkDirtyEvent(pos.x(), pos.z()));
        });
    }

}
