package net.ytpanel.folia_1_20_5;

import net.ytpanel.paper_helper.BasePaperWorldRegion;
import net.ytpanel.common.YTPanelWorldRegion;
import org.bukkit.Server;

import java.nio.file.Path;

public class FoliaWorldRegion extends BasePaperWorldRegion implements YTPanelWorldRegion {
    public FoliaWorldRegion(Server server, Path regionPath) {
        super(server, regionPath);
    }
}
