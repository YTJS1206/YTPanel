package net.ytpanel.controller.api;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import net.ytpanel.YTPanel;
import net.ytpanel.common.YTPanelGameMode;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.utils.Utils;
import net.ytpanel.controller.BaseController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PlayersController extends BaseController {
    public PlayersController(YTPanel plugin) {
        super(plugin);
    }

    public Handler getPlayersOverview = ctx -> {
        HashMap<String, Object> obj = new HashMap<>();
        obj.put("maxPlayerCount", server.getMaxPlayerCount());
        obj.put("whitelist", server.isWhitelistEnabled());
        sendResponse(ctx, obj);
    };

    public Handler getPlayers = ctx -> { // for mcp
        List<String> whitelistedNames = server.getWhitelist().getNames();

        HashMap<String, Object> obj = new HashMap<>();
        List<HashMap<String, Object>> players = server.getPlayers().stream()
                .map(player -> (
                        player.serialize(server.isWhitelistEnabled(), whitelistedNames, null)
                ))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        obj.put("players", players);
        sendResponse(ctx, obj);
    };

    public Handler giveOp = ctx -> {
        YTPanelPlayer player = getTargetPlayer(ctx);
        if(player == null) return;
        player.giveOp();
        sendResponse(ctx, HttpStatus.OK);
    };

    public Handler depriveOp = ctx -> {
        YTPanelPlayer player = getTargetPlayer(ctx);
        if(player == null) return;
        player.depriveOp();
        sendResponse(ctx, HttpStatus.OK);
    };

    public Handler kickPlayer = ctx -> {
        YTPanelPlayer player = getTargetPlayer(ctx);
        if(player == null) return;
        if(!player.isOnline()) {
            sendResponse(ctx, HttpStatus.FORBIDDEN, "Player is offline.");
            return;
        }
        String reason = ctx.queryParam("r");
        player.kick(reason != null ? Utils.base64ToString(reason) : null);
        sendResponse(ctx, HttpStatus.OK);
    };

    public Handler banPlayer = ctx -> {
        YTPanelPlayer player = getTargetPlayer(ctx);
        if(player == null) return;
        String reason = ctx.queryParam("r");
        player.ban(reason != null ? Utils.base64ToString(reason) : null);
        sendResponse(ctx, HttpStatus.OK);
    };

    public Handler pardonPlayer = ctx -> {
        YTPanelPlayer player = getTargetPlayer(ctx);
        if(player == null) return;
        player.pardon();
        sendResponse(ctx, HttpStatus.OK);
    };

    public Handler setGamemode = ctx -> {
        YTPanelPlayer player = getTargetPlayer(ctx);
        if(player == null) return;
        String gamemode = ctx.queryParam("gm");
        if(gamemode == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Gamemode is required.");
            return;
        }
        player.setGameMode(YTPanelGameMode.fromString(gamemode));
        sendResponse(ctx, HttpStatus.OK);
    };

    public Handler deletePlayerData = ctx -> {
        String uuid = ctx.queryParam("uuid");
        if(uuid == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Uuid is required.");
            return;
        }

        if(server.getPlayer(uuid) == null) {
            sendResponse(ctx, HttpStatus.NOT_FOUND, "Player not found.");
            return;
        }

        server.removePlayerData(uuid);
        sendResponse(ctx, HttpStatus.OK);
    };

    private YTPanelPlayer getTargetPlayer(Context ctx) {
        String uuid = ctx.queryParam("uuid");
        if(uuid == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Uuid is required.");
            return null;
        }

        final YTPanelPlayer player = server.getPlayer(uuid);
        if(player == null) {
            sendResponse(ctx, HttpStatus.NOT_FOUND, "Player not found.");
            return null;
        }

        return player;
    }
}
