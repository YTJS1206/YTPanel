package net.ytpanel.paper_helper.config;

import net.ytpanel.config.ConfigManager;
import net.ytpanel.config.YTPanelConfiguration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigManagerImpl implements ConfigManager {
    private final FileConfiguration configSrc;
    private final JavaPlugin plugin;

    public ConfigManagerImpl(FileConfiguration configSrc, JavaPlugin plugin) {
        this.configSrc = configSrc;
        this.plugin = plugin;
    }

    @Override
    public YTPanelConfiguration get() {
        return new YTPanelConfiguration(
                configSrc.getString("accessKey"),
                configSrc.getString("salt"),
                configSrc.getString("webServerHost", YTPanelConfiguration.defaultConfig.webServerHost),
                configSrc.getInt("webServerPort", YTPanelConfiguration.defaultConfig.webServerPort),
                configSrc.getInt("mcdrSocketPort"),
                configSrc.getInt("mapPrerenderConcurrent", YTPanelConfiguration.defaultConfig.mapPrerenderConcurrent),
                configSrc.getInt("monitorSnapshotInterval", YTPanelConfiguration.defaultConfig.monitorSnapshotInterval),
                configSrc.getBoolean("monitorHistoryEnabled", YTPanelConfiguration.defaultConfig.monitorHistoryEnabled),
                configSrc.getInt("monitorHistoryMinuteRetentionDays", YTPanelConfiguration.defaultConfig.monitorHistoryMinuteRetentionDays),
                configSrc.getInt("monitorHistoryQuarterHourRetentionDays", YTPanelConfiguration.defaultConfig.monitorHistoryQuarterHourRetentionDays),
                configSrc.getInt("monitorHistoryHourlyRetentionDays", YTPanelConfiguration.defaultConfig.monitorHistoryHourlyRetentionDays),
                configSrc.getInt("serverRestartDelay", YTPanelConfiguration.defaultConfig.serverRestartDelay),
                configSrc.getBoolean("cookieSecure", YTPanelConfiguration.defaultConfig.cookieSecure),
                configSrc.getBoolean("proxyHeaders", YTPanelConfiguration.defaultConfig.proxyHeaders),
                configSrc.getBoolean("oidcEnabled", YTPanelConfiguration.defaultConfig.oidcEnabled),
                configSrc.getString("oidcDiscoveryUrl"),
                configSrc.getString("oidcClientId"),
                configSrc.getString("oidcClientSecret"),
                configSrc.getString("oidcDisplayName")
        );
    }

    @Override
    public void set(YTPanelConfiguration config) {
        configSrc.set("accessKey", config.accessKey);
        configSrc.set("salt", config.salt);
        configSrc.set("webServerHost", config.webServerHost);
        configSrc.set("webServerPort", config.webServerPort);
        configSrc.set("mcdrSocketPort", config.mcdrSocketPort);
        configSrc.set("mapPrerenderConcurrent", config.mapPrerenderConcurrent);
        configSrc.set("monitorSnapshotInterval", config.monitorSnapshotInterval);
        configSrc.set("monitorHistoryEnabled", config.monitorHistoryEnabled);
        configSrc.set("monitorHistoryMinuteRetentionDays", config.monitorHistoryMinuteRetentionDays);
        configSrc.set("monitorHistoryQuarterHourRetentionDays", config.monitorHistoryQuarterHourRetentionDays);
        configSrc.set("monitorHistoryHourlyRetentionDays", config.monitorHistoryHourlyRetentionDays);
        configSrc.set("serverRestartDelay", config.serverRestartDelay);
        configSrc.set("cookieSecure", config.cookieSecure);
        configSrc.set("proxyHeaders", config.proxyHeaders);
        configSrc.set("oidcEnabled", config.oidcEnabled);
        configSrc.set("oidcDiscoveryUrl", config.oidcDiscoveryUrl);
        configSrc.set("oidcClientId", config.oidcClientId);
        configSrc.set("oidcClientSecret", config.oidcClientSecret);
        configSrc.set("oidcDisplayName", config.oidcDisplayName);
        plugin.saveConfig();
    }
}
