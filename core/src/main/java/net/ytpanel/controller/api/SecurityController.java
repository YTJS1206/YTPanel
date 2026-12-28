package net.ytpanel.controller.api;

import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import io.javalin.validation.ValidationException;
import net.ytpanel.YTPanel;
import net.ytpanel.config.YTPanelConfiguration;
import net.ytpanel.controller.BaseController;
import net.ytpanel.web.AccessKeyHasher;
import net.ytpanel.web.JwtManager;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

public class SecurityController extends BaseController {
    public SecurityController(YTPanel plugin) {
        super(plugin);
    }

    public Handler updateAccessKey = ctx -> {
        RequestBodyType reqBody;
        try {
            reqBody = ctx.bodyValidator(RequestBodyType.class)
                    .check(body -> AccessKeyHasher.isValidInputLength(body.currentKey()), "Invalid current key.")
                    .check(body -> AccessKeyHasher.isValidNewKeyLength(body.newKey()), "Invalid new key.")
                    .get();
        } catch (ValidationException e) {
            sendResponse(ctx, HttpStatus.BAD_REQUEST, "Invalid request body.");
            return;
        }

        YTPanelConfiguration config = plugin.getConfig();
        try(AccessKeyHasher.RequestSlot slot = AccessKeyHasher.tryAcquireRequestSlot()) {
            if(slot == null) {
                ctx.header("Retry-After", "1");
                sendResponse(ctx, HttpStatus.TOO_MANY_REQUESTS, "Too many authentication requests are in progress.");
                return;
            }

            if(AccessKeyHasher.verify(reqBody.currentKey(), config.accessKey) == AccessKeyHasher.VerifyResult.INVALID) {
                sendResponse(ctx, HttpStatus.FORBIDDEN, "Access key mismatch.");
                return;
            }

            // Save new access key
            JwtManager.revokeAllTokens();
            config.accessKey = AccessKeyHasher.hash(reqBody.newKey());
            plugin.setConfig(config);
        }

        String token = JwtManager.generateToken(config.accessKey, config.salt);
        try {
            ctx.cookie(JwtManager.createCookie("token", token, (int) TimeUnit.DAYS.toSeconds(1), config.cookieSecure));
        } catch (NoSuchMethodError e) {
            //
        }
        sendResponse(ctx, new HashMap<>());
    };

    private record RequestBodyType(String currentKey, String newKey) {}
}
