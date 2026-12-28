package net.ytpanel.forge_1_21_11;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;
import net.ytpanel.common.YTPanelWhitelist;
import net.ytpanel.forge_helper.BaseForgeWhitelist;

import java.io.IOException;
import java.util.UUID;

public class ForgeWhitelist extends BaseForgeWhitelist implements YTPanelWhitelist {
    public ForgeWhitelist(UserWhiteList whitelist) {
        super(whitelist);
    }

    @Override
    public void add(YTPanelWhitelistEntry entry) throws IOException {
        if(getNames().contains(entry.name())) return;
        GameProfile profile = new GameProfile(UUID.fromString(entry.uuid()), entry.name());
        whitelist.add(new UserWhiteListEntry(new NameAndId(profile)));
        whitelist.save();
    }

    @Override
    public void remove(YTPanelWhitelistEntry entry) throws IOException {
        if(!getNames().contains(entry.name())) return;
        GameProfile profile = new GameProfile(UUID.fromString(entry.uuid()), entry.name());
        whitelist.remove(new UserWhiteListEntry(new NameAndId(profile)));
        whitelist.save();
    }
}
