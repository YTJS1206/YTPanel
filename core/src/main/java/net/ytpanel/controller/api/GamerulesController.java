package net.ytpanel.controller.api;

import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import io.javalin.validation.ValidationException;
import net.ytpanel.YTPanel;
import net.ytpanel.common.YTPanelDimension;
import net.ytpanel.controller.BaseController;

import java.util.HashMap;

public class GamerulesController extends BaseController {
    public GamerulesController(YTPanel plugin) {
        super(plugin);
    }

    public Handler getGamerules = ctx -> {
        final String dimName = ctx.pathParam("dimName");
        YTPanelDimension dimension = YTPanelDimension.fromString(dimName);
        if(dimension == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Illegal dimension name.");
            return;
        }

        HashMap<String, Object> obj = new HashMap<>();
        obj.put("gamerules", server.getGamerules(dimension));
        sendResponse(ctx, obj);
    };

    public Handler changeGamerule = ctx -> {
        final String dimName = ctx.pathParam("dimName");
        YTPanelDimension dimension = YTPanelDimension.fromString(dimName);
        if(dimension == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Illegal dimension name.");
            return;
        }

        GamerulesEditRequestBodyType reqBody;
        try {
            reqBody = ctx.bodyValidator(GamerulesEditRequestBodyType.class)
                    .check(body -> body.gamerules() != null, "Gamerules is missing.")
                    .get();
        } catch (ValidationException e) {
            sendBodyValidationError(ctx, e);
            return;
        }

        server.setGamerules(dimension, reqBody.gamerules());
        sendResponse(ctx, HttpStatus.OK);
    };

    public Handler patchGamerule = ctx -> { // for mcp
        final String dimName = ctx.pathParam("dimName");
        YTPanelDimension dimension = YTPanelDimension.fromString(dimName);
        if(dimension == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Illegal dimension name.");
            return;
        }

        final String key = ctx.queryParam("key");
        final String value = ctx.queryParam("value");
        if(key == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Key is missing.");
            return;
        }
        if(value == null) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Value is missing.");
            return;
        }

        HashMap<String, Object> gamerules = server.getGamerules(dimension);
        if(!gamerules.containsKey(key)) {
            sendResponse(ctx, HttpStatus.NOT_FOUND, "Cannot find the specified gamerule.");
            return;
        }
        gamerules.put(key, value);
        server.setGamerules(dimension, gamerules);
        sendResponse(ctx, HttpStatus.OK);
    };

    private record GamerulesEditRequestBodyType(HashMap<String, Object> gamerules) {}
}
