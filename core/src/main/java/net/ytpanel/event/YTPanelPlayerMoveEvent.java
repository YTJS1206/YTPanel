package net.ytpanel.event;

import cn.ytpanel.api.event.PlayerMoveEvent;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.common.YTPanelPlayerPosition;
import net.ytpanel.extension.api.ExtensionAPI;

public class YTPanelPlayerMoveEvent extends YTPanelEvent {
    private final YTPanelPlayer player;
    private final YTPanelPlayerPosition position;

    public YTPanelPlayerMoveEvent(YTPanelPlayer player) {
        this(player, null);
    }

    public YTPanelPlayerMoveEvent(YTPanelPlayer player, YTPanelPlayerPosition position) {
        this.player = player;
        this.position = position;
    }

    public YTPanelPlayerPosition getPosition() {
        return position != null ? position : player.getPosition();
    }

    public YTPanelPlayer getPlayer() {
        return player;
    }

    @Override
    public PlayerMoveEvent toAPIEvent(ExtensionAPI api) {
        return new PlayerMoveEvent(api.createPlayerHandle(player.getUUID()));
    }
}
