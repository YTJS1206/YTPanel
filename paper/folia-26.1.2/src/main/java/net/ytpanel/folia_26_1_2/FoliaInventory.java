package net.ytpanel.folia_26_1_2;

import net.ytpanel.paper_helper.BasePaperInventory;
import net.ytpanel.paper_helper.TaskRunner;
import org.bukkit.entity.Player;

public class FoliaInventory extends BasePaperInventory {
    public FoliaInventory(TaskRunner runner, Player player) {
        super(runner, player);
    }

    @Override
    protected String keyOfCount() {
        return "count";
    }

    @Override
    protected String keyOfNBT() {
        return "components";
    }
}