package net.ytpanel.paper_1_19_4;

import net.ytpanel.paper_helper.BasePaperOfflineInventory;

import java.nio.file.Path;

public class PaperOfflineInventory extends BasePaperOfflineInventory {
    public PaperOfflineInventory(Path playerDataPath) {
        super(playerDataPath);
    }

    @Override
    protected String keyOfCount() {
        return "Count";
    }

    @Override
    protected String keyOfNBT() {
        return "tag";
    }

    @Override
    protected boolean usesEquipmentTag() {
        return false;
    }
}
