package net.ytpanel.endpoint;

import io.javalin.websocket.*;
import net.ytpanel.YTPanel;
import net.ytpanel.terminal.LogListenerManager;
import net.ytpanel.terminal.MCDRConnector;
import org.eclipse.jetty.websocket.api.Session;

import java.util.concurrent.atomic.AtomicBoolean;

public class TerminalEndpoint extends BaseEndpoint {
    private static class TerminalPacket<D> extends Packet<D> {
        public static final String INIT = "init";
        public static final String LOG = "log";
        public static final String MCDRLOG = "mcdr-log";
        public static final String AUTOCOMPLETE = "autocomplete";
        public static final String COMMAND = "command";

        public TerminalPacket(String type, D data) {
            super(type, data);
        }
    }

    private record AutocompletePacketData(String command, int argIndex) {}

    private final LogListenerManager logListenerManager;
    private MCDRConnector mcdrConnector;

    // To avoid duplicated log listener from registering,
    // which can lead to plenty duplicated logs in the frontend terminal
    private static final AtomicBoolean hasLogListenerRegistered = new AtomicBoolean(false);
    private static final AtomicBoolean hasMCDRLogListenerRegistered = new AtomicBoolean(false);

    public TerminalEndpoint(WsConfig ws, YTPanel plugin) {
        super(ws, plugin);

        logListenerManager = plugin.getLogListenerManager();
        if(hasLogListenerRegistered.compareAndSet(false, true)) {
            logListenerManager.addListener(log -> {
                broadcast(new TerminalPacket<>(TerminalPacket.LOG, log));
            });
        }

        if(YTPanel.isMCDRBridgeActive()) {
            mcdrConnector = new MCDRConnector(plugin, plugin.getConfig().mcdrSocketPort);
            mcdrConnector.connect();
            if(hasMCDRLogListenerRegistered.compareAndSet(false, true)) {
                mcdrConnector.addListener(log -> {
                    broadcast(new TerminalPacket<>(TerminalPacket.MCDRLOG, log));
                });
            }
        }
    }

    @Override
    protected String getSocketPath(WsContext ctx) {
        return "/socket/terminal";
    }

    @Override
    public void onConnect(WsContext ctx) {
        Session session = ctx.session;

        ctx.send(new TerminalPacket<>(TerminalPacket.INIT, logListenerManager.getRecentLogs()));

        subscribe(session, TerminalPacket.COMMAND, String.class, (msgCtx, command) -> {
            if(YTPanel.isMCDRBridgeActive() && command.startsWith("!!") && mcdrConnector != null) {
                mcdrConnector.send(command);
                return;
            }
            if(command.startsWith("/")) {
                command = command.substring(1);
            }
            plugin.getServer().sendServerCommand(command);
        });

        subscribe(session, TerminalPacket.AUTOCOMPLETE, AutocompletePacketData.class, (msgCtx, data) -> {
            if(data.argIndex() == 1) {
                ctx.send(new TerminalPacket<>(TerminalPacket.AUTOCOMPLETE, plugin.getServer().getCommands()));
                return;
            }
            ctx.send(new TerminalPacket<>(TerminalPacket.AUTOCOMPLETE, plugin.getServer().getCommandTabList(data.argIndex(), data.command())));
        });
    }

    @Override
    public void onShutdown() {
        logListenerManager.clearListeners();
        if(mcdrConnector != null) {
            mcdrConnector.clearListeners();
            mcdrConnector.dispose();
            mcdrConnector = null;
        }
        hasLogListenerRegistered.set(false);
        hasMCDRLogListenerRegistered.set(false);
    }
}
