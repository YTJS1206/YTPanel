package net.ytpanel.folia_1_21_11;

import net.ytpanel.paper_helper.BasePaperSave;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelSave;
import net.ytpanel.common.YTPanelWorldRegion;
import org.bukkit.Server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class FoliaSave extends BasePaperSave implements YTPanelSave {
    public FoliaSave(Main plugin, Server server, Path path) {
        super(plugin, server, path);
    }

    @Override
    protected void setRuntimeDefaultGameMode(YTPanelGameMode gamemode) {
        runner.runTask(() -> super.setRuntimeDefaultGameMode(gamemode));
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
                        FoliaWorldRegion region = new FoliaWorldRegion(server, path);
                        regions.add(region);
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return regions;
    }
}
