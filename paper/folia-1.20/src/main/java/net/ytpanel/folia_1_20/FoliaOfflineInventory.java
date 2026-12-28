package net.ytpanel.folia_1_20;

import net.ytpanel.paper_helper.BasePaperOfflineInventory;

import java.nio.file.Path;

public class FoliaOfflineInventory extends BasePaperOfflineInventory {
    public FoliaOfflineInventory(Path playerDataPath) {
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
