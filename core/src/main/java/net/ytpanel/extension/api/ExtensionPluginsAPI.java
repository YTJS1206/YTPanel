package net.ytpanel.extension.api;

import cn.ytpanel.api.exception.ActLaterException;
import cn.ytpanel.api.plugins.PluginInfo;
import cn.ytpanel.api.plugins.PluginsAPI;
import net.ytpanel.common.YTPanelPlugin;
import net.ytpanel.extension.ExtensionContext;
import net.ytpanel.utils.Utils;

import java.util.*;

public final class ExtensionPluginsAPI implements PluginsAPI {
    private final ExtensionContext ctx;

    ExtensionPluginsAPI(ExtensionContext ctx) {
        this.ctx = Objects.requireNonNull(ctx, "ctx");
    }

    @Override
    public List<PluginInfo> getPlugins() {
        return ctx.call("get plugins", () -> {
            List<PluginInfo> plugins = new ArrayList<>();
            for(YTPanelPlugin plugin : ctx.getServer().getPlugins()) {
                plugins.add(toPluginInfo(plugin));
            }
            return Collections.unmodifiableList(plugins);
        });
    }

    @Override
    public Optional<PluginInfo> getPlugin(String fileName) {
        validateFileName(fileName);
        return ctx.call("get plugin", () -> {
            for(YTPanelPlugin plugin : ctx.getServer().getPlugins()) {
                if(fileName.equals(plugin.fileName())) {
                    return Optional.of(toPluginInfo(plugin));
                }
            }
            return Optional.empty();
        });
    }

    @Override
    public void setEnabled(String fileName, boolean enabled) throws ActLaterException {
        validateFileName(fileName);
        ctx.run("set plugin enabled status", () -> {
            try {
                ctx.getServer().togglePlugin(fileName, enabled);
            } catch (net.ytpanel.exception.ActLaterException e) {
                throw new ActLaterException();
            }
        });
    }

    @Override
    public void deletePlugin(String fileName) throws ActLaterException {
        validateFileName(fileName);
        ctx.run("delete plugin", () -> {
            try {
                ctx.getServer().deletePlugin(fileName);
            } catch (net.ytpanel.exception.ActLaterException e) {
                throw new ActLaterException();
            }
        });
    }

    private static void validateFileName(String fileName) {
        Objects.requireNonNull(fileName, "fileName");
        if(!Utils.isSafeFileName(fileName) || (
                !fileName.endsWith(".jar")
                && !fileName.endsWith(".jar" + YTPanelPlugin.DISABLED_SUFFIX)
        )) {
            throw new IllegalArgumentException("Invalid plugin file name: " + fileName);
        }
    }

    private static PluginInfo toPluginInfo(YTPanelPlugin plugin) {
        return new PluginInfo(
                plugin.fileName(),
                plugin.name(),
                plugin.version(),
                plugin.description(),
                plugin.authors(),
                plugin.website(),
                plugin.icon(),
                plugin.fileSize(),
                plugin.enabled(),
                plugin.loaded()
        );
    }
}
