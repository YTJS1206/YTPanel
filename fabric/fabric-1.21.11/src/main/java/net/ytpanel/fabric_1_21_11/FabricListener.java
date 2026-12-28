package net.ytpanel.fabric_1_21_11;

import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.message.MessageType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayerPosition;
import net.ytpanel.event.*;
import net.ytpanel.fabric_helper.BaseFabricListener;
import net.ytpanel.fabric_helper.event.PlayerGameModeChangeEvent;

public class FabricListener extends BaseFabricListener {

    public FabricListener() {
        ServerLifecycleEvents.SERVER_STARTED.register(this::registerListeners);
    }

    private void registerListeners(MinecraftServer server) {
        ServerPlayerEvents.JOIN.register(player -> {
            FabricPlayer wrapped = new FabricPlayer(player, server);
            seedPlayerPosition(player.getUuid(), wrapped.getPosition());
            EventManager.get().emit(EventType.PLAYER_JOIN, new YTPanelPlayerJoinEvent(wrapped));
        });

        ServerPlayerEvents.LEAVE.register(player -> {
            removePlayerPosition(player.getUuid());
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
            for(var player : tickServer.getPlayerManager().getPlayerList()) {
                String save = player.getEntityWorld().getRegistryKey() == World.OVERWORLD ? overworldSave : null;
                YTPanelPlayerPosition position = trackPlayerPosition(player.getUuid(), player.getX(), player.getY(), player.getZ(), save);
                if(position == null) continue;

                EventManager.get().emit(EventType.PLAYER_MOVE, new YTPanelPlayerMoveEvent(new FabricPlayer(player, tickServer), position));
            }
        });

        ServerMessageEvents.CHAT_MESSAGE.register((message, player, type) -> {
            if(!type.type().matchesKey(MessageType.CHAT)) return;
            EventManager.get().emit(EventType.PLAYER_CHAT, new YTPanelPlayerChatEvent(
                    player.getName().getString(),
                    player.getUuidAsString(),
                    message.getContent().getString(),
                    System.currentTimeMillis()
            ));
        });

        ServerChunkEvents.CHUNK_GENERATE.register((world, chunk) -> {
            if(world.getRegistryKey() != World.OVERWORLD) return;

            ChunkPos pos = chunk.getPos();
            EventManager.get().emit(EventType.CHUNK_DIRTY, new YTPanelChunkDirtyEvent(pos.x, pos.z));
        });
    }

}
