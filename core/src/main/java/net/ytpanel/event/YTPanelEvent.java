package net.ytpanel.event;

import cn.ytpanel.api.event.ExtensionEvent;
import net.ytpanel.extension.api.ExtensionAPI;

public abstract class YTPanelEvent {
    public abstract ExtensionEvent toAPIEvent(ExtensionAPI api) throws UnsupportedOperationException;
}
