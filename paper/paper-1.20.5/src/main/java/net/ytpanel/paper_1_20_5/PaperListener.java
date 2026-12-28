package net.ytpanel.paper_1_20_5;

import net.ytpanel.paper_helper.BasePaperListener;
import net.ytpanel.paper_helper.BasePaperPlayer;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.event.*;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PaperListener extends BasePaperListener implements Listener {
    private final Main plugin;

    public PaperListener(Main plugin) {
        super(plugin);
        this.plugin = plugin;
    }

    @Override
    protected BasePaperPlayer createPlayer(Player player) {
        return new PaperPlayer(plugin, player);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        EventManager.get().emit(EventType.PLAYER_JOIN, new YTPanelPlayerJoinEvent(new PaperPlayer(plugin, event.getPlayer())));
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        EventManager.get().emit(EventType.PLAYER_LEAVE, new YTPanelPlayerLeaveEvent(new PaperPlayer(plugin, event.getPlayer())));
    }

    @EventHandler
    public void onPlayerGameModeChange(PlayerGameModeChangeEvent event) {
        final GameMode gamemode = event.getNewGameMode();
        YTPanelGameMode ytpanelGamemode;
        switch(gamemode) {
            case ADVENTURE -> ytpanelGamemode = YTPanelGameMode.ADVENTURE;
            case SURVIVAL -> ytpanelGamemode = YTPanelGameMode.SURVIVAL;
            case CREATIVE -> ytpanelGamemode = YTPanelGameMode.CREATIVE;
            case SPECTATOR -> ytpanelGamemode = YTPanelGameMode.SPECTATOR;
            default -> ytpanelGamemode = null;
        }
        EventManager.get().emit(EventType.PLAYER_GAMEMODE_CHANGE, new YTPanelPlayerGameModeChangeEvent(new PaperPlayer(plugin, event.getPlayer()), ytpanelGamemode));
    }
}
