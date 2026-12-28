package net.ytpanel.event;

import cn.ytpanel.api.event.PlayerLeaveEvent;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.extension.api.ExtensionAPI;

public class YTPanelPlayerLeaveEvent extends YTPanelEvent {
    private final YTPanelPlayer player;

    public YTPanelPlayerLeaveEvent(YTPanelPlayer player) {
        this.player = player;
    }

    public YTPanelPlayer getPlayer() {
        return player;
    }

    @Override
    public PlayerLeaveEvent toAPIEvent(ExtensionAPI api) {
        return new PlayerLeaveEvent(api.createPlayerHandle(player.getUUID()));
    }
}
