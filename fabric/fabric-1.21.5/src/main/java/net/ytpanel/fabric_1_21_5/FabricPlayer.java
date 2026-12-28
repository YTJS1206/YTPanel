package net.ytpanel.fabric_1_21_5;

import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.BannedPlayerList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.fabric_helper.BaseFabricPlayer;

import java.util.Date;

public class FabricPlayer extends BaseFabricPlayer implements YTPanelPlayer {
    public FabricPlayer(ServerPlayerEntity player) {
        super(player, player.getServer());
    }

    @Override
    protected boolean isInMapWorld() {
        return player.getWorld().getRegistryKey() == World.OVERWORLD;
    }

    @Override
    public boolean isOp() {
        if(player == null) return false;

        return playerManager.isOperator(profile);
    }
    
    @Override
    public FabricInventory getInventory() {
        return new FabricInventory(player, server);
    }

    @Override
    public YTPanelGameMode getGameMode() {
        if(player == null) return null;

        GameMode gamemode = player.getGameMode();
        return YTPanelGameMode.fromId(gamemode.getIndex());
    }

    @Override
    public void setGameMode(YTPanelGameMode gamemode) {
        if(player == null) return;

        player.changeGameMode(GameMode.byIndex(gamemode.getId()));
    }

    @Override
    public void giveOp() {
        if(isOp()) return;
        playerManager.addToOperators(profile);
    }

    @Override
    public void depriveOp() {
        if(!isOp()) return;
        playerManager.removeFromOperators(profile);
    }

    @Override
    public void kick(String reason) {
        player.networkHandler.disconnect(Text.of(reason));
    }

    @Override
    public void ban(String reason) {
        BannedPlayerList bannedList = playerManager.getUserBanList();
        BannedPlayerEntry entry = new BannedPlayerEntry(profile, new Date(), null, null, reason);
        bannedList.add(entry);
        kick(reason);
    }

    @Override
    public int getPing() {
        return player.networkHandler.getLatency();
    }
}
