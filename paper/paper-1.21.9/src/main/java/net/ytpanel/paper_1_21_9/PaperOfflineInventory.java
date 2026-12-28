package net.ytpanel.paper_1_21_9;

import net.ytpanel.paper_helper.BasePaperOfflineInventory;

import java.nio.file.Path;

public class PaperOfflineInventory extends BasePaperOfflineInventory {
    public PaperOfflineInventory(Path playerDataPath) {
        super(playerDataPath);
    }

    @Override
    protected String keyOfCount() {
        return "count";
    }

    @Override
    protected String keyOfNBT() {
        return "components";
    }

    @Override
    protected boolean usesEquipmentTag() {
        return true;
    }
}
