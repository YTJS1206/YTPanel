package net.ytpanel.neoforge_helper.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.ytpanel.config.YTPanelConfiguration;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<String> ACCESS_KEY = BUILDER.define("accessKey", YTPanelConfiguration.defaultConfig.accessKey);
    public static final ModConfigSpec.ConfigValue<String> SALT = BUILDER.define("salt", YTPanelConfiguration.defaultConfig.salt);
    public static final ModConfigSpec.ConfigValue<String> WEB_SERVER_HOST = BUILDER.define("webServerHost", YTPanelConfiguration.defaultConfig.webServerHost);
    public static final ModConfigSpec.IntValue WEB_SERVER_PORT = BUILDER.defineInRange("webServerPort", YTPanelConfiguration.defaultConfig.webServerPort, 1, 65535);
    public static final ModConfigSpec.IntValue MCDR_SOCKET_PORT = BUILDER.defineInRange("mcdrSocketPort", YTPanelConfiguration.defaultConfig.mcdrSocketPort, 1, 65535);
    public static final ModConfigSpec.IntValue MAP_PRERENDER_CONCURRENT = BUILDER.defineInRange("mapPrerenderConcurrent", YTPanelConfiguration.defaultConfig.mapPrerenderConcurrent, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue MONITOR_SNAPSHOT_INTERVAL = BUILDER.defineInRange("monitorSnapshotInterval", YTPanelConfiguration.defaultConfig.monitorSnapshotInterval, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.BooleanValue MONITOR_HISTORY_ENABLED = BUILDER.define("monitorHistoryEnabled", YTPanelConfiguration.defaultConfig.monitorHistoryEnabled);
    public static final ModConfigSpec.IntValue MONITOR_HISTORY_MINUTE_RETENTION_DAYS = BUILDER.defineInRange("monitorHistoryMinuteRetentionDays", YTPanelConfiguration.defaultConfig.monitorHistoryMinuteRetentionDays, 1, 30);
    public static final ModConfigSpec.IntValue MONITOR_HISTORY_QUARTER_HOUR_RETENTION_DAYS = BUILDER.defineInRange("monitorHistoryQuarterHourRetentionDays", YTPanelConfiguration.defaultConfig.monitorHistoryQuarterHourRetentionDays, 1, 365);
    public static final ModConfigSpec.IntValue MONITOR_HISTORY_HOURLY_RETENTION_DAYS = BUILDER.defineInRange("monitorHistoryHourlyRetentionDays", YTPanelConfiguration.defaultConfig.monitorHistoryHourlyRetentionDays, 1, 3650);
    public static final ModConfigSpec.IntValue SERVER_RESTART_DELAY = BUILDER.defineInRange("serverRestartDelay", YTPanelConfiguration.defaultConfig.serverRestartDelay, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.BooleanValue COOKIE_SECURE = BUILDER.define("cookieSecure", YTPanelConfiguration.defaultConfig.cookieSecure);
    public static final ModConfigSpec.BooleanValue PROXY_HEADERS = BUILDER.define("proxyHeaders", YTPanelConfiguration.defaultConfig.proxyHeaders);
    public static final ModConfigSpec.BooleanValue OIDC_ENABLED = BUILDER.define("oidcEnabled", YTPanelConfiguration.defaultConfig.oidcEnabled);
    public static final ModConfigSpec.ConfigValue<String> OIDC_DISCOVERY_URL = BUILDER.define("oidcDiscoveryUrl", YTPanelConfiguration.defaultConfig.oidcDiscoveryUrl);
    public static final ModConfigSpec.ConfigValue<String> OIDC_CLIENT_ID = BUILDER.define("oidcClientId", YTPanelConfiguration.defaultConfig.oidcClientId);
    public static final ModConfigSpec.ConfigValue<String> OIDC_CLIENT_SECRET = BUILDER.define("oidcClientSecret", YTPanelConfiguration.defaultConfig.oidcClientSecret);
    public static final ModConfigSpec.ConfigValue<String> OIDC_DISPLAY_NAME = BUILDER.define("oidcDisplayName", YTPanelConfiguration.defaultConfig.oidcDisplayName);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
