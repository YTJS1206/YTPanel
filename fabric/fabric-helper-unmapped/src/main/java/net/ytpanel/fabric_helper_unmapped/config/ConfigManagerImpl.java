package net.ytpanel.fabric_helper_unmapped.config;

import net.ytpanel.config.ConfigManager;
import net.ytpanel.config.YTPanelConfiguration;
import net.fabricmc.loader.api.FabricLoader;
import net.ytpanel.fabric_config.JsonConfiguration;

public class ConfigManagerImpl implements ConfigManager {
    private final JsonConfiguration<YTPanelConfiguration> configSrc;

    public ConfigManagerImpl() {
        this.configSrc = new JsonConfiguration<>(
                FabricLoader.getInstance().getConfigDir().resolve("ytpanel.json"),
                YTPanelConfiguration.defaultConfig,
                YTPanelConfiguration.class
        );
    }

    @Override
    public YTPanelConfiguration get() {
        return configSrc.get();
    }

    @Override
    public void set(YTPanelConfiguration config) {
        configSrc.set(config);
        configSrc.save();
    }
}
