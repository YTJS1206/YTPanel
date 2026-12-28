package net.ytpanel.neoforge_1_21_1;

import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.ytpanel.common.*;
import net.ytpanel.neoforge_helper.BaseNeoSave;
import net.ytpanel.utils.Utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class NeoSave extends BaseNeoSave implements YTPanelSave {
    private CompoundTag rootNbt;
    private CompoundTag nbt;

    public NeoSave(MinecraftServer server, Path path) {
        super(server, path);

        try {
            rootNbt = NbtIo.readCompressed(savePath.resolve("level.dat"), NbtAccounter.unlimitedHeap());
            nbt = rootNbt.getCompound("Data");
            if(nbt.isEmpty()) {
                throw new IOException("Cannot find a valid level.dat");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void saveNbt() throws IOException {
        rootNbt.put("Data", nbt);
        NbtIo.writeCompressed(rootNbt, savePath.resolve("level.dat"));
    }

    @Override
    public String getDisplayName() {
        return nbt.getString("LevelName").replaceAll("\u00C2", "");
    }

    @Override
    public void setDisplayName(String displayName) throws IOException {
        nbt.putString("LevelName", displayName);
        saveNbt();
    }

    @Override
    public YTPanelGameMode getDefaultGameMode() {
        if(isPrimaryWorld()) return YTPanelGameMode.fromId(server.getDefaultGameType().getId());

        int gamemode = nbt.getInt("GameType");
        return YTPanelGameMode.fromId(gamemode);
    }

    @Override
    public void setDefaultGameMode(YTPanelGameMode gamemode) throws IOException {
        if(isPrimaryWorld()) server.setDefaultGameType(GameType.byId(gamemode.getId()));

        nbt.putInt("GameType", gamemode.getId());
        saveNbt();
    }

    @Override
    public YTPanelDifficulty getDifficulty() throws IOException {
        if(isPrimaryWorld()) return YTPanelDifficulty.fromId(getCurrentWorld().getDifficulty().getId());

        byte difficulty = nbt.getByte("Difficulty");
        return YTPanelDifficulty.fromId(difficulty);
    }

    @Override
    public void setDifficulty(YTPanelDifficulty difficulty) throws IOException {
        if(isPrimaryWorld()) server.setDifficulty(Difficulty.byName(difficulty.getName()), true);

        nbt.putByte("Difficulty", (byte) difficulty.getId());
        saveNbt();
    }

    @Override
    public boolean isDifficultyLocked() throws IOException {
        if(isPrimaryWorld()) return getCurrentWorld().getLevelData().isDifficultyLocked();

        return nbt.getByte("DifficultyLocked") == 1;
    }

    @Override
    public void setDifficultyLocked(boolean locked) throws IOException {
        if(isPrimaryWorld()) server.setDifficultyLocked(locked);

        nbt.putByte("DifficultyLocked", (byte) (locked ? 1 : 0));
        saveNbt();
    }

    @Override
    public boolean isHardcore() throws IOException {
        if(isPrimaryWorld()) return server.isHardcore();

        return nbt.getByte("hardcore") == 1;
    }

    @Override
    public void setHardcoreEnabled(boolean enabled) throws IOException {
        if(isPrimaryWorld()) {
            PrimaryLevelData worldData = (PrimaryLevelData) getCurrentWorld().getLevelData();
            LevelSettings currentSettings = worldData.getLevelSettings();
            LevelSettings newSettings = new LevelSettings(
                    currentSettings.levelName(),
                    currentSettings.gameType(),
                    enabled,
                    currentSettings.difficulty(),
                    currentSettings.allowCommands(),
                    currentSettings.gameRules(),
                    currentSettings.getDataConfiguration()
            );
            try {
                Field settingsField = PrimaryLevelData.class.getDeclaredField("settings");
                settingsField.setAccessible(true);
                settingsField.set(worldData, newSettings);
            } catch (ReflectiveOperationException e) {
                //
            }
            try {
                Field hardcoreField = DedicatedServerProperties.class.getDeclaredField("hardcore");
                hardcoreField.setAccessible(true);
                hardcoreField.setBoolean(((DedicatedServer) server).getProperties(), enabled);
            } catch (ReflectiveOperationException e) {
                throw new IOException("Cannot update runtime hardcore setting", e);
            }
        }

        // Persist the startup setting only for the save selected in server.properties.
        if(isSelected()) {
            YTPanelServer.writePropertiesContent(YTPanelServer.getPropertiesContent().replaceAll("hardcore=.+", "hardcore="+ enabled));
        }

        nbt.putByte("hardcore", (byte) (enabled ? 1 : 0));
        saveNbt();
    }

    @Override
    public HashMap<String, Boolean> getDatapacks() {
        HashMap<String, Boolean> datapacks = new HashMap<>();
        CompoundTag datapacksNbt = nbt.getCompound("DataPacks");
        datapacksNbt.getList("Enabled", Tag.TAG_STRING).forEach(tag -> datapacks.put(tag.getAsString(), true));
        datapacksNbt.getList("Disabled", Tag.TAG_STRING).forEach(tag -> datapacks.put(tag.getAsString(), false));
        return datapacks;
    }

    @Override
    public void toggleDatapack(String id, boolean enabled) throws IOException {
        Boolean currentEnabled = getDatapacks().get(id);
        if(currentEnabled == null || currentEnabled == enabled) return;
        if(id.equals("vanilla")) return;

        if(isPrimaryWorld()) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "datapack "+ (enabled ? "enable" : "disable") +" \""+ id +"\"");
        }

        CompoundTag datapacksNbt = nbt.getCompound("DataPacks");
        if(enabled) {
            datapacksNbt.getList("Disabled", Tag.TAG_STRING).remove(StringTag.valueOf(id));
            datapacksNbt.getList("Enabled", Tag.TAG_STRING).add(StringTag.valueOf(id));
        } else {
            datapacksNbt.getList("Enabled", Tag.TAG_STRING).remove(StringTag.valueOf(id));
            datapacksNbt.getList("Disabled", Tag.TAG_STRING).add(StringTag.valueOf(id));
        }
        saveNbt();
    }

    @Override
    public List<YTPanelWorldRegion> getRegions() {
        List<YTPanelWorldRegion> regions = new ArrayList<>();

        Path regionFolderPath = savePath.resolve("region");
        if(!regionFolderPath.toFile().exists()) return regions;

        try(Stream<Path> stream = Files.list(regionFolderPath)) {
            stream.filter(path -> (
                            path.toString().endsWith(".mca")
                                    && path.toFile().isFile()
                    ))
                    .map(Path::toAbsolutePath)
                    .forEach(path -> {
                        NeoWorldRegion region = new NeoWorldRegion(server, savePath.getFileName().toString(), path);
                        regions.add(region);
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return regions;
    }
}
