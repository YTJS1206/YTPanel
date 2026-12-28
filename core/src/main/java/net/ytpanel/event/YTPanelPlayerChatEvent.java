package net.ytpanel.event;

import cn.ytpanel.api.event.ExtensionEvent;
import net.ytpanel.extension.api.ExtensionAPI;

public class YTPanelPlayerChatEvent extends YTPanelEvent {
    private final String name;
    private final String uuid;
    private final String text;
    private final long time;

    public YTPanelPlayerChatEvent(String name, String uuid, String text, long time) {
        this.name = name;
        this.uuid = uuid;
        this.text = text;
        this.time = time;
    }

    public String getName() {
        return name;
    }

    public String getUUID() {
        return uuid;
    }

    public String getText() {
        return text;
    }

    public long getTime() {
        return time;
    }

    @Override
    public ExtensionEvent toAPIEvent(ExtensionAPI api) {
        throw new UnsupportedOperationException("YTPanelPlayerChatEvent is not open to extension API.");
    }
}
