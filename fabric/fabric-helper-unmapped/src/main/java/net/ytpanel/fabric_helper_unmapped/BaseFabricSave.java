package net.ytpanel.fabric_helper_unmapped;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import net.ytpanel.common.YTPanelSave;
import net.ytpanel.common.YTPanelServer;
import net.ytpanel.utils.Utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Properties;

public abstract class BaseFabricSave implements YTPanelSave {
    protected final MinecraftServer server;
    protected final Path savePath;

    public BaseFabricSave(MinecraftServer server, Path path) {
        this.server = server;
        savePath = path;
    }

    protected abstract void saveNbt() throws IOException;
    protected abstract void saveDifficultySettings() throws IOException;

    protected ServerLevel getCurrentWorld() {
        return server.overworld();
    }

    @Override
    public String getName() {
        return savePath.getFileName().toString();
    }

    @Override
    public Path getPath() {
        return savePath.toAbsolutePath();
    }

    @Override
    public long getSize() throws IOException {
        return Utils.getDirectorySize(savePath);
    }

    @Override
    public boolean isPrimaryWorld() {
        return server.getWorldPath(LevelResource.LEVEL_DATA_FILE).getParent().getFileName().toString().equals(getName());
    }

    @Override
    public boolean isSelected() throws IOException {
        Properties properties = new Properties();
        properties.load(new FileInputStream(YTPanelServer.serverPropertiesPath.toFile()));
        return properties.getProperty("level-name").replaceAll("\u00c2", "").equals(getName());
    }

    @Override
    public void setToCurrent() throws IOException {
        if(isSelected()) return;
        YTPanelServer.writePropertiesContent(YTPanelServer.getPropertiesContent().replaceAll("level-name=.+", "level-name="+ getName()));
    }

    @Override
    public void delete() throws IOException {
        Utils.deleteDirectoryRecursively(savePath);
    }
}
