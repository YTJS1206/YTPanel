package net.ytpanel.event;

import cn.ytpanel.api.event.PlayerJoinEvent;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.extension.api.ExtensionAPI;

public class YTPanelPlayerJoinEvent extends YTPanelEvent {
    private final YTPanelPlayer player;

    public YTPanelPlayerJoinEvent(YTPanelPlayer player) {
        this.player = player;
    }

    public YTPanelPlayer getPlayer() {
        return player;
    }

    @Override
    public PlayerJoinEvent toAPIEvent(ExtensionAPI api) {
        return new PlayerJoinEvent(api.createPlayerHandle(player.getUUID()));
    }
}
