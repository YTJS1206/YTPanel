package net.ytpanel.neoforge_1_21_5;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.CreateFluidSourceEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayerPosition;
import net.ytpanel.event.*;
import net.ytpanel.neoforge_helper.BaseNeoListener;

public class NeoListener extends BaseNeoListener {
    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();
        NeoPlayer wrapped = new NeoPlayer(player);
        seedPlayerPosition(player.getUUID(), wrapped.getPosition());
        EventManager.get().emit(EventType.PLAYER_JOIN, new YTPanelPlayerJoinEvent(wrapped));
    }

    @SubscribeEvent
    public void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        removePlayerPosition(event.getEntity().getUUID());
        EventManager.get().emit(EventType.PLAYER_LEAVE, new YTPanelPlayerLeaveEvent(new NeoPlayer((ServerPlayer) event.getEntity())));
    }

    @SubscribeEvent
    public void onPlayerGameModeChange(PlayerEvent.PlayerChangeGameModeEvent event) {
        final GameType gamemode = event.getNewGameMode();
        YTPanelGameMode ytpanelGamemode;
        switch(gamemode) {
            case ADVENTURE -> ytpanelGamemode = YTPanelGameMode.ADVENTURE;
            case SURVIVAL -> ytpanelGamemode = YTPanelGameMode.SURVIVAL;
            case CREATIVE -> ytpanelGamemode = YTPanelGameMode.CREATIVE;
            case SPECTATOR -> ytpanelGamemode = YTPanelGameMode.SPECTATOR;
            default -> ytpanelGamemode = null;
        }
        EventManager.get().emit(EventType.PLAYER_GAMEMODE_CHANGE, new YTPanelPlayerGameModeChangeEvent(new NeoPlayer((ServerPlayer) event.getEntity()), ytpanelGamemode));
    }

    @SubscribeEvent
    public void onPlayerMove(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        String overworldSave = getOverworldSaveName(server);
        for(ServerPlayer player : server.getPlayerList().getPlayers()) {
            String save = player.level().dimension() == Level.OVERWORLD ? overworldSave : null;
            YTPanelPlayerPosition position = trackPlayerPosition(player.getUUID(), player.getX(), player.getY(), player.getZ(), save);
            if(position == null) continue;

            EventManager.get().emit(EventType.PLAYER_MOVE, new YTPanelPlayerMoveEvent(new NeoPlayer(player), position));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        EventManager.get().emit(EventType.PLAYER_CHAT, new YTPanelPlayerChatEvent(
                player.getName().getString(),
                player.getUUID().toString(),
                event.getMessage().getString(),
                System.currentTimeMillis()
        ));
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onBlockMultiPlace(BlockEvent.EntityMultiPlaceEvent event) {
        for(BlockSnapshot snapshot : event.getReplacedBlockSnapshots()) {
            emitDirtyChunk((ServerLevel) event.getLevel(), snapshot.getPos());
        }
    }

    @SubscribeEvent
    public void onBlockExplode(ExplosionEvent.Detonate event) {
        for(BlockPos pos : event.getAffectedBlocks()) {
            emitDirtyChunk((ServerLevel) event.getLevel(), pos);
        }
    }

    @SubscribeEvent
    public void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onCreateFluidSource(CreateFluidSourceEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onCropGrow(CropGrowEvent.Post event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onBlockToolModification(BlockEvent.BlockToolModificationEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onSaplingGrowTree(BlockGrowFeatureEvent event) {
        emitDirtyChunk((ServerLevel) event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        ServerLevel world = (ServerLevel) event.getLevel();
        if(world.dimension() != Level.OVERWORLD) return;

        ChunkPos pos = event.getChunk().getPos();
        EventManager.get().emit(EventType.CHUNK_DIRTY, new YTPanelChunkDirtyEvent(pos.x, pos.z));
    }

    private static void emitDirtyChunk(ServerLevel world, BlockPos pos) {
        if(world.dimension() != Level.OVERWORLD) return;

        EventManager.get().emit(EventType.CHUNK_DIRTY, new YTPanelChunkDirtyEvent(pos.getX() >> 4, pos.getZ() >> 4));
    }
}
