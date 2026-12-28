package net.ytpanel.fabric_1_20_2;

import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.message.MessageType;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayerPosition;
import net.ytpanel.event.*;
import net.ytpanel.fabric_helper.BaseFabricListener;
import net.ytpanel.fabric_helper.event.PlayerGameModeChangeEvent;

public class FabricListener extends BaseFabricListener {

    public FabricListener() {
        ServerPlayConnectionEvents.JOIN.register((networkHandler, sender, server) -> {
            FabricPlayer player = new FabricPlayer(networkHandler.getPlayer());
            seedPlayerPosition(networkHandler.getPlayer().getUuid(), player.getPosition());
            EventManager.get().emit(EventType.PLAYER_JOIN, new YTPanelPlayerJoinEvent(player));
        });

        ServerPlayConnectionEvents.DISCONNECT.register((networkHandler, server) -> {
            removePlayerPosition(networkHandler.getPlayer().getUuid());
            EventManager.get().emit(EventType.PLAYER_LEAVE, new YTPanelPlayerLeaveEvent(new FabricPlayer(networkHandler.getPlayer())));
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
            EventManager.get().emit(EventType.PLAYER_GAMEMODE_CHANGE, new YTPanelPlayerGameModeChangeEvent(new FabricPlayer(player), ytpanelGamemode));
        }));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            String overworldSave = getOverworldSaveName(server);
            for(var player : server.getPlayerManager().getPlayerList()) {
                String save = player.getWorld().getRegistryKey() == World.OVERWORLD ? overworldSave : null;
                YTPanelPlayerPosition position = trackPlayerPosition(player.getUuid(), player.getX(), player.getY(), player.getZ(), save);
                if(position == null) continue;

                EventManager.get().emit(EventType.PLAYER_MOVE, new YTPanelPlayerMoveEvent(new FabricPlayer(player), position));
            }
        });

        ServerMessageEvents.CHAT_MESSAGE.register((message, player, type) -> {
            Registry<MessageType> registry = player.getServer().getRegistryManager().get(RegistryKeys.MESSAGE_TYPE);
            if(!registry.getKey(type.type()).filter(MessageType.CHAT::equals).isPresent()) return;
            EventManager.get().emit(EventType.PLAYER_CHAT, new YTPanelPlayerChatEvent(
                    player.getName().getString(),
                    player.getUuid().toString(),
                    message.getContent().getString(),
                    System.currentTimeMillis()
            ));
        });

        ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if(world.getRegistryKey() != World.OVERWORLD) return;

            ChunkPos pos = chunk.getPos();
            EventManager.get().emit(EventType.CHUNK_DIRTY, new YTPanelChunkDirtyEvent(pos.x, pos.z));
        });
    }

}
