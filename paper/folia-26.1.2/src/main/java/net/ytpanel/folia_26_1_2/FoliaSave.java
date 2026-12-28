package net.ytpanel.folia_26_1_2;

import de.tr7zw.changeme.nbtapi.handler.NBTHandlers;
import de.tr7zw.changeme.nbtapi.iface.ReadWriteNBT;
import net.ytpanel.annotation.Rewrite;
import net.ytpanel.paper_helper.BasePaperSave;
import net.ytpanel.paper_helper.utils.PaperUtils;
import net.ytpanel.common.YTPanelDifficulty;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelSave;
import net.ytpanel.common.YTPanelWorldRegion;
import org.bukkit.Difficulty;
import org.bukkit.Server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class FoliaSave extends BasePaperSave implements YTPanelSave {
    protected ReadWriteNBT difficultySettingsNbt;

    public FoliaSave(Main plugin, Server server, Path path) {
        super(plugin, server, path);

        difficultySettingsNbt = nbt.getCompound("difficulty_settings");
    }

    private void saveDifficultySettings() throws IOException {
        nbt.set("difficulty_settings", difficultySettingsNbt, NBTHandlers.STORE_READWRITE_TAG);
        saveNbt();
    }

    @Rewrite
    @Override
    public Path getNetherPath() {
        return Path.of("dimensions/minecraft/the_nether");
    }

    @Rewrite
    @Override
    public Path getTheEndPath() {
        return Path.of("dimensions/minecraft/the_end");
    }

    @Rewrite
    @Override
    public YTPanelDifficulty getDifficulty() throws IOException {
        if(isPrimaryWorld()) return YTPanelDifficulty.fromId(getCurrentWorld().getDifficulty().getValue());

        String difficulty = difficultySettingsNbt.getString("difficulty");
        return YTPanelDifficulty.fromString(difficulty);
    }

    @Rewrite
    @Override
    public void setDifficulty(YTPanelDifficulty difficulty) throws IOException {
        if(isPrimaryWorld()) {
            runner.runTask(() -> {
                switch(difficulty) {
                    case PEACEFUL -> getCurrentWorld().setDifficulty(Difficulty.PEACEFUL);
                    case EASY -> getCurrentWorld().setDifficulty(Difficulty.EASY);
                    case NORMAL -> getCurrentWorld().setDifficulty(Difficulty.NORMAL);
                    case HARD -> getCurrentWorld().setDifficulty(Difficulty.HARD);
                }
            });
        }

        difficultySettingsNbt.setString("difficulty", difficulty.getName());
        saveDifficultySettings();
    }

    @Rewrite
    @Override
    public boolean isDifficultyLocked() throws IOException {
        if(isPrimaryWorld()) return PaperUtils.isDifficultyLocked(getCurrentWorld());

        return difficultySettingsNbt.getByte("locked") == 1;
    }

    @Rewrite
    @Override
    public void setDifficultyLocked(boolean locked) throws IOException {
        if(isPrimaryWorld()) setRuntimeDifficultyLocked(locked);

        difficultySettingsNbt.setByte("locked", (byte) (locked ? 1 : 0));
        saveDifficultySettings();
    }

    @Rewrite
    @Override
    public boolean isHardcore() throws IOException {
        if(isPrimaryWorld()) return getCurrentWorld().isHardcore();

        return difficultySettingsNbt.getByte("hardcore") == 1;
    }

    @Rewrite
    @Override
    public void setHardcoreEnabled(boolean enabled) throws IOException {
        if(isPrimaryWorld()) {
            runner.runTask(() -> getCurrentWorld().setHardcore(enabled));
        }

        difficultySettingsNbt.setByte("hardcore", (byte) (enabled ? 1 : 0));
        saveDifficultySettings();
    }

    @Override
    protected void setRuntimeDefaultGameMode(YTPanelGameMode gamemode) {
        runner.runTask(() -> super.setRuntimeDefaultGameMode(gamemode));
    }

    @Override
    public List<YTPanelWorldRegion> getRegions() {
        List<YTPanelWorldRegion> regions = new ArrayList<>();

        Path regionFolderPath = savePath.resolve("dimensions/minecraft/overworld/region");
        if(!regionFolderPath.toFile().exists()) return regions;

        try(Stream<Path> stream = Files.list(regionFolderPath)) {
            stream.filter(path -> (
                            path.toString().endsWith(".mca")
                                    && path.toFile().isFile()
                    ))
                    .map(Path::toAbsolutePath)
                    .forEach(path -> {
                        FoliaWorldRegion region = new FoliaWorldRegion(server, path);
                        regions.add(region);
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return regions;
    }
}
