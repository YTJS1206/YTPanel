package com.example.extension;

import cn.ytpanel.api.*;
import cn.ytpanel.api.event.PlayerGameModeChangeEvent;
import cn.ytpanel.api.event.PlayerInventoryChangeEvent;
import cn.ytpanel.api.event.PlayerJoinEvent;
import cn.ytpanel.api.server.ServerAPI;
import io.javalin.http.HandlerType;

@Extension
public class Main {
    private YTPanelAPI api;

    @ExtensionLoad
    public void load(YTPanelAPI api) {
        this.api = api;
        api.logInfo("Example extension loaded");

        ServerAPI server = api.getServer();
        api.logInfo("Server Info: "+ server.getServerType().getName() +" "+ server.getMinecraftVersion());
        api.logInfo("Server Motd: "+ server.getMotd());
        api.logInfo("Players: "+ server.getOnlinePlayers().size() +" / "+ server.getMaxPlayerCount());

        api.addHandler("/test", HandlerType.GET, ctx -> {
            ctx.result("Hello World");
        });
    }

    @ExtensionUnload
    public void unload() {
        api.logInfo("Example extension unloaded");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        api.logInfo("Player joined: "+ event.getPlayer().getName());
    }

    @EventHandler
    public void onPlayerInventoryChange(PlayerInventoryChangeEvent event) {
        api.logInfo("Player inventory changed: "+ event.getPlayer().getName());
    }

    @EventHandler
    public void onPlayerGameModeChange(PlayerGameModeChangeEvent event) {
        api.logInfo("Player gamemode changed: "+ event.getPlayer().getName() +", gamemode: "+ event.getGameMode());
    }
}
