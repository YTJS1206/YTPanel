package net.ytpanel.neoforge_helper;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;
import net.ytpanel.common.YTPanelWhitelist;
import net.ytpanel.utils.Utils;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public abstract class BaseNeoWhitelist implements YTPanelWhitelist {
    protected final UserWhiteList whitelist;
    protected final Path whitelistPath;

    public BaseNeoWhitelist(UserWhiteList whitelist) {
        this.whitelist = whitelist;
        whitelistPath = whitelist.getFile().toPath();
    }

    @Override
    public List<String> getNames() throws IOException {
        whitelist.load();
        return Arrays.asList(whitelist.getUserList());
    }

    @Override
    public List<YTPanelWhitelistEntry> getEntries() throws IOException {
        final String jsonStr = Utils.readTextFile(whitelistPath);
        final Type listType = new TypeToken<List<YTPanelWhitelistEntry>>() {}.getType();
        Gson gson = new Gson();
        return gson.fromJson(jsonStr, listType);
    }

    @Override
    public void write(List<YTPanelWhitelistEntry> entries) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Utils.writeTextFile(whitelistPath, gson.toJson(entries));
        whitelist.load();
    }

    @Override
    public void add(YTPanelWhitelistEntry entry) throws IOException {
        if(getNames().contains(entry.name())) return;
        GameProfile profile = new GameProfile(UUID.fromString(entry.uuid()), entry.name());
        whitelist.add(new UserWhiteListEntry(profile));
        whitelist.save();
    }

    @Override
    public void remove(YTPanelWhitelistEntry entry) throws IOException {
        if(!getNames().contains(entry.name())) return;
        GameProfile profile = new GameProfile(UUID.fromString(entry.uuid()), entry.name());
        whitelist.remove(new UserWhiteListEntry(profile));
        whitelist.save();
    }
}
