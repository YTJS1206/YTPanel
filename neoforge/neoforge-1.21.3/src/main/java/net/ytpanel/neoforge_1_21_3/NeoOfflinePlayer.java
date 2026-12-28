package net.ytpanel.neoforge_1_21_3;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.*;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.neoforge_helper.BaseNeoOfflinePlayer;

import java.io.IOException;
import java.util.UUID;

public class NeoOfflinePlayer extends BaseNeoOfflinePlayer implements YTPanelPlayer {
    public NeoOfflinePlayer(MinecraftServer server, UUID uuid) {
        super(server, uuid);
    }

    @Override
    public NeoOfflineInventory getInventory() {
        return new NeoOfflineInventory(playerDataPath);
    }

    @Override
    protected double[] readPosition() {
        try {
            CompoundTag nbt = NbtIo.readCompressed(playerDataPath, NbtAccounter.unlimitedHeap());
            var pos = nbt.getList("Pos", Tag.TAG_DOUBLE);
            return new double[]{pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)};
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new double[3];
    }

    @Override
    public YTPanelGameMode getGameMode() {
        try {
            CompoundTag nbt = NbtIo.readCompressed(playerDataPath, NbtAccounter.unlimitedHeap());
            int gamemodeId = nbt.getInt("playerGameType");
            return YTPanelGameMode.fromId(gamemodeId);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void setGameMode(YTPanelGameMode gamemode) {
        try {
            CompoundTag nbt = NbtIo.readCompressed(playerDataPath, NbtAccounter.unlimitedHeap());
            nbt.putInt("playerGameType", gamemode.getId());
            NbtIo.writeCompressed(nbt, playerDataPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
