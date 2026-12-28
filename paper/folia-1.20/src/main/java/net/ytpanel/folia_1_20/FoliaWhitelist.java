package net.ytpanel.folia_1_20;

import net.ytpanel.paper_helper.BasePaperWhitelist;
import net.ytpanel.common.YTPanelWhitelist;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;

import java.io.IOException;
import java.util.*;

public class FoliaWhitelist extends BasePaperWhitelist implements YTPanelWhitelist {
    public FoliaWhitelist(Main plugin, Server server, Set<OfflinePlayer> playerList) {
        super(plugin, server, playerList);
    }
}