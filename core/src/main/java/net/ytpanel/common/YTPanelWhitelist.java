package net.ytpanel.common;

import java.io.IOException;
import java.util.List;

public interface YTPanelWhitelist {
    List<String> getNames() throws IOException;
    List<YTPanelWhitelistEntry> getEntries() throws IOException;
    void write(List<YTPanelWhitelistEntry> entries) throws IOException;
    void add(YTPanelWhitelistEntry entry) throws IOException;
    void remove(YTPanelWhitelistEntry entry) throws IOException;

    record YTPanelWhitelistEntry(String name, String uuid) {}
}
