package net.ytpanel.fabric_1_21_11;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.Whitelist;
import net.minecraft.server.WhitelistEntry;
import net.ytpanel.common.YTPanelWhitelist;
import net.ytpanel.fabric_helper.BaseFabricWhitelist;

import java.io.IOException;
import java.util.UUID;

public class FabricWhitelist extends BaseFabricWhitelist implements YTPanelWhitelist {
    public FabricWhitelist(Whitelist whitelist) {
        super(whitelist);
    }

    @Override
    public void add(YTPanelWhitelistEntry entry) throws IOException {
        if(getNames().contains(entry.name())) return;
        GameProfile profile = new GameProfile(UUID.fromString(entry.uuid()), entry.name());
        whitelist.add(new WhitelistEntry(new PlayerConfigEntry(profile)));
        whitelist.save();
    }

    @Override
    public void remove(YTPanelWhitelistEntry entry) throws IOException {
        if(!getNames().contains(entry.name())) return;
        GameProfile profile = new GameProfile(UUID.fromString(entry.uuid()), entry.name());
        whitelist.remove(new WhitelistEntry(new PlayerConfigEntry(profile)));
        whitelist.save();
    }
}
