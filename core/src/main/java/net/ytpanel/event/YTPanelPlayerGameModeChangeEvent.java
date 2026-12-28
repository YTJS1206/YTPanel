package net.ytpanel.event;

import cn.ytpanel.api.event.PlayerGameModeChangeEvent;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.extension.api.ExtensionAPI;

public class YTPanelPlayerGameModeChangeEvent extends YTPanelEvent {
    private final YTPanelPlayer player;
    private final YTPanelGameMode gamemode;

    public YTPanelPlayerGameModeChangeEvent(YTPanelPlayer player, YTPanelGameMode gamemode) {
        this.player = player;
        this.gamemode = gamemode;
    }

    public YTPanelPlayer getPlayer() {
        return player;
    }

    public YTPanelGameMode getGameMode() {
        return gamemode;
    }

    @Override
    public PlayerGameModeChangeEvent toAPIEvent(ExtensionAPI api) {
        return new PlayerGameModeChangeEvent(
            api.createPlayerHandle(player.getUUID()),
            gamemode.toAPITyped()
        );
    }
}
