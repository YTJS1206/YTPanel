package net.ytpanel.endpoint;

import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsContext;
import net.ytpanel.YTPanel;
import net.ytpanel.monitor.MonitorData;
import net.ytpanel.monitor.MonitorManager;

import java.util.List;
import java.util.function.Consumer;

public class MonitorEndpoint extends BaseEndpoint {
    private static class MonitorPacket<D> extends Packet<D> {
        public static final String INIT = "init";
        public static final String UPDATE = "update";

        public MonitorPacket(String type, D data) {
            super(type, data);
        }
    }

    private final MonitorManager monitorManager;
    private final Consumer<MonitorData> updateListener;

    public MonitorEndpoint(WsConfig ws, YTPanel plugin) {
        super(ws, plugin);

        monitorManager = plugin.getMonitorManager();

        updateListener = (MonitorData data) -> broadcast(new MonitorPacket<>(MonitorPacket.UPDATE, data));
        monitorManager.addUpdateListener(updateListener);
    }

    @Override
    protected String getSocketPath(WsContext ctx) {
        return "/socket/monitor";
    }

    @Override
    public void onConnect(WsContext ctx) {
        List<MonitorData> history = monitorManager.getHistory(parseInitLimit(ctx.queryParam("limit")));
        ctx.send(new MonitorPacket<>(MonitorPacket.INIT, history));
    }

    @Override
    public void onShutdown() {
        monitorManager.removeUpdateListener(updateListener);
    }

    private int parseInitLimit(String initLimit) {
        if(initLimit == null || initLimit.isBlank()) {
            return MonitorManager.MAX_HISTORY_SIZE;
        }

        try {
            return Integer.parseInt(initLimit);
        } catch (NumberFormatException ignored) {
            return MonitorManager.MAX_HISTORY_SIZE;
        }
    }
}
