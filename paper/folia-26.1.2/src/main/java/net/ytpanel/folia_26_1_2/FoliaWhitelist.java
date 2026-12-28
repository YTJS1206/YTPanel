package net.ytpanel.folia_26_1_2;

import net.ytpanel.paper_helper.BasePaperWhitelist;
import net.ytpanel.common.YTPanelWhitelist;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;

import java.util.*;

public class FoliaWhitelist extends BasePaperWhitelist implements YTPanelWhitelist {
    public FoliaWhitelist(Main plugin, Server server, Set<OfflinePlayer> playerList) {
        super(plugin, server, playerList);
    }
}