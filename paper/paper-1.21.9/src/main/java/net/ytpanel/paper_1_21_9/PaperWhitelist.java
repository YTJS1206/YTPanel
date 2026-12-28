package net.ytpanel.paper_1_21_9;

import net.ytpanel.paper_helper.BasePaperWhitelist;
import net.ytpanel.common.YTPanelWhitelist;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;

import java.util.*;

public class PaperWhitelist extends BasePaperWhitelist implements YTPanelWhitelist {
    public PaperWhitelist(Main plugin, Server server, Set<OfflinePlayer> playerList) {
        super(plugin, server, playerList);
    }
}
