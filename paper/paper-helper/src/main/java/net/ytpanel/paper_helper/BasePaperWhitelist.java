package net.ytpanel.paper_helper;

import net.ytpanel.common.YTPanelWhitelist;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public abstract class BasePaperWhitelist implements YTPanelWhitelist {
    protected final JavaPlugin plugin;
    protected final TaskRunner runner;
    protected final Server server;
    protected final Set<OfflinePlayer> whitelist;

    public BasePaperWhitelist(JavaPlugin plugin, Server server, Set<OfflinePlayer> playerList) {
        this.plugin = plugin;
        runner = (TaskRunner) plugin;
        this.server = server;
        whitelist = playerList;
    }

    @Override
    public List<String> getNames() {
        List<String> list = new ArrayList<>();
        for(OfflinePlayer player : whitelist) {
            list.add(player.getName());
        }
        return list;
    }

    @Override
    public List<YTPanelWhitelistEntry> getEntries() {
        List<YTPanelWhitelistEntry> entries = new ArrayList<>();
        for(OfflinePlayer player : whitelist) {
            entries.add(new YTPanelWhitelistEntry(player.getName(), player.getUniqueId().toString()));
        }
        return entries;
    }

    @Override
    public void write(List<YTPanelWhitelistEntry> entries) {
        final List<YTPanelWhitelistEntry> oldEntries = getEntries();
        for(YTPanelWhitelistEntry entry : oldEntries) {
            remove(entry);
        }
        for(YTPanelWhitelistEntry entry : entries) {
            add(entry);
        }
    }

    @Override
    public void add(YTPanelWhitelistEntry entry) {
        if(getNames().contains(entry.name())) return;
        runner.runTask(() -> {
            server.getOfflinePlayer(UUID.fromString(entry.uuid())).setWhitelisted(true);
            server.reloadWhitelist();
        });
    }

    @Override
    public void remove(YTPanelWhitelistEntry entry) {
        if(!getNames().contains(entry.name())) return;
        runner.runTask(() -> {
            server.getOfflinePlayer(UUID.fromString(entry.uuid())).setWhitelisted(false);
            server.reloadWhitelist();
        });
    }
}
