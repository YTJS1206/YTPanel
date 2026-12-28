package net.ytpanel.folia_1_21_11;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.ytpanel.paper_helper.BasePaperListener;
import net.ytpanel.paper_helper.BasePaperPlayer;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.event.*;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class FoliaListener extends BasePaperListener implements Listener {
    private final Main plugin;
    private final ConcurrentHashMap<UUID, ScheduledTask> playerPositionTasks = new ConcurrentHashMap<>();

    public FoliaListener(Main plugin) {
        super(plugin, false);
        this.plugin = plugin;

        for(Player player : Bukkit.getOnlinePlayers()) {
            onPlayerTrackStart(player);
        }
    }

    @Override
    protected BasePaperPlayer createPlayer(Player player) {
        return new FoliaPlayer(plugin, player);
    }

    @Override
    protected void onPlayerTrackStart(Player player) {
        UUID uuid = player.getUniqueId();
        onPlayerTrackStop(uuid);

        final AtomicReference<ScheduledTask> taskRef = new AtomicReference<>();
        ScheduledTask task = player.getScheduler().runAtFixedRate(
            plugin,
            scheduledTask -> samplePlayerPosition(player),
            () -> {
                ScheduledTask current = taskRef.get();
                if(current != null && playerPositionTasks.remove(uuid, current)) {
                    removePlayerPosition(uuid);
                }
            },
            POSITION_POLL_INTERVAL_TICKS,
            POSITION_POLL_INTERVAL_TICKS
        );
        if(task != null) {
            playerPositionTasks.put(uuid, task);
            taskRef.set(task);
            if(task.isCancelled() && playerPositionTasks.remove(uuid, task)) {
                removePlayerPosition(uuid);
            }
        }
    }

    @Override
    protected void onPlayerTrackStop(UUID uuid) {
        ScheduledTask task = playerPositionTasks.remove(uuid);
        if(task != null && !task.isCancelled()) {
            task.cancel();
        }
    }

    @Override
    protected void onPositionTrackingStop() {
        for(ScheduledTask task : playerPositionTasks.values()) {
            if(!task.isCancelled()) {
                task.cancel();
            }
        }
        playerPositionTasks.clear();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        EventManager.get().emit(EventType.PLAYER_JOIN, new YTPanelPlayerJoinEvent(new FoliaPlayer(plugin, event.getPlayer())));
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        EventManager.get().emit(EventType.PLAYER_LEAVE, new YTPanelPlayerLeaveEvent(new FoliaPlayer(plugin, event.getPlayer())));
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
        EventManager.get().emit(EventType.PLAYER_GAMEMODE_CHANGE, new YTPanelPlayerGameModeChangeEvent(new FoliaPlayer(plugin, event.getPlayer()), ytpanelGamemode));
    }
}
