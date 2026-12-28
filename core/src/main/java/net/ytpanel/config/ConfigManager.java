package net.ytpanel.config;

public interface ConfigManager {
    YTPanelConfiguration get();
    void set(YTPanelConfiguration config);
}
