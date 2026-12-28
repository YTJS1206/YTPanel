package net.ytpanel.neoforge_1_21_5;

import net.minecraft.server.level.ServerPlayer;
import net.ytpanel.common.YTPanelPlayer;
import net.ytpanel.neoforge_helper.BaseNeoPlayer;

public class NeoPlayer extends BaseNeoPlayer implements YTPanelPlayer {
    public NeoPlayer(ServerPlayer player) {
        super(player);
    }

    @Override
    public NeoInventory getInventory() {
        return new NeoInventory(player, server);
    }
}
