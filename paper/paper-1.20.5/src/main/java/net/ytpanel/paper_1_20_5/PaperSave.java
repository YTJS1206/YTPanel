package net.ytpanel.paper_1_20_5;

import net.ytpanel.paper_helper.BasePaperSave;
import net.ytpanel.common.YTPanelSave;
import net.ytpanel.common.YTPanelWorldRegion;
import org.bukkit.Server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class PaperSave extends BasePaperSave implements YTPanelSave {
    public PaperSave(Main plugin, Server server, Path path) {
        super(plugin, server, path);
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
                        PaperWorldRegion region = new PaperWorldRegion(server, path);
                        regions.add(region);
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return regions;
    }
}
