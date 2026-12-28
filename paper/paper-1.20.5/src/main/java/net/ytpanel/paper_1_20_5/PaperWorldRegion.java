package net.ytpanel.paper_1_20_5;

import net.ytpanel.paper_helper.BasePaperWorldRegion;
import net.ytpanel.common.YTPanelWorldRegion;
import org.bukkit.Server;

import java.nio.file.Path;

public class PaperWorldRegion extends BasePaperWorldRegion implements YTPanelWorldRegion {
    public PaperWorldRegion(Server server, Path regionPath) {
        super(server, regionPath);
    }
}
