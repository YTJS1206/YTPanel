package net.ytpanel.event;

import cn.ytpanel.api.event.PlayerInventoryChangeEvent;
import cn.ytpanel.api.player.PlayerAPI;
import net.ytpanel.YTPanel;
import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.common.YTPanelServer;
import net.ytpanel.extension.api.ExtensionAPI;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;

public class YTPanelPlayerInventoryChangeEvent extends YTPanelEvent {
    private static final long POLL_INTERVAL_MS = 1000;

    private static final ConcurrentHashMap<String, String> inventoryHashMap = new ConcurrentHashMap<>();
    private static ScheduledExecutorService executor;
    private static ScheduledFuture<?> pollFuture;

    private final YTPanelPlayer player;
    private final YTPanelInventory inventory;
    private final String hash;

    public YTPanelPlayerInventoryChangeEvent(YTPanelPlayer player, YTPanelInventory inventory, String hash) {
        this.player = player;
        this.inventory = inventory;
        this.hash = hash;
    }

    public YTPanelPlayer getPlayer() {
        return player;
    }

    public YTPanelInventory getInventory() {
        return inventory;
    }

    public String getHash() {
        return hash;
    }

    @Override
    public PlayerInventoryChangeEvent toAPIEvent(ExtensionAPI api) {
        PlayerAPI playerHandle = api.createPlayerHandle(player.getUUID());
        return new PlayerInventoryChangeEvent(playerHandle, playerHandle.getInventory());
    }

    public static synchronized void registerPoller(YTPanel plugin) {
        if(executor != null) return;

        executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "YTPanel-Inventory-Poller");
            thread.setDaemon(true);
            return thread;
        });

        pollFuture = executor.scheduleAtFixedRate(() -> poll(plugin), 0, POLL_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    public static synchronized void shutdown() {
        if(pollFuture != null) {
            pollFuture.cancel(false);
            pollFuture = null;
        }
        if(executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        inventoryHashMap.clear();
    }

    private static void poll(YTPanel plugin) {
        YTPanelServer server = plugin.getServer();
        if(server == null) return;

        Set<String> onlineUuidSet = new HashSet<>();
        for(YTPanelPlayer player : server.getOnlinePlayers()) {
            if(player == null) continue;
            onlineUuidSet.add(player.getUUID());

            YTPanelInventory inventory = player.getInventory();
            String newHash = inventory.getHash();
            String oldHash = inventoryHashMap.put(player.getUUID(), newHash);
            if(oldHash == null || !oldHash.equals(newHash)) {
                EventManager.get().emit(EventType.PLAYER_INVENTORY_CHANGE, new YTPanelPlayerInventoryChangeEvent(player, inventory, newHash));
            }
        }

        inventoryHashMap.keySet().retainAll(onlineUuidSet);
    }
}