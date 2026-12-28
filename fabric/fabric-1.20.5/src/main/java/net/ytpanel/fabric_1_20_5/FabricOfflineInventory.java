package net.ytpanel.fabric_1_20_5;

import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelInventoryType;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.*;
import net.ytpanel.fabric_helper.BaseFabricOfflineInventory;
import net.ytpanel.fabric_helper.utils.FabricUtils;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class FabricOfflineInventory extends BaseFabricOfflineInventory {
    public FabricOfflineInventory(Path playerDataPath) {
        super(playerDataPath);

        try {
            nbt = NbtIo.readCompressed(playerDataPath, NbtSizeTracker.ofUnlimitedBytes());
            nbtList = nbt.getList("Inventory", NbtElement.COMPOUND_TYPE);
            enderNbtList = nbt.getList("EnderItems", NbtElement.COMPOUND_TYPE);
        } catch (IOException e) {
            e.printStackTrace();
        }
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
    protected void saveNbt() throws IOException {
        NbtIo.writeCompressed(nbt, playerDataPath);
    }


    @Override
    public List<YTPanelItemStack> getItems(YTPanelInventoryType inventoryType) {
        List<YTPanelItemStack> items = YTPanelInventory.createEmptyItems(inventoryType);
        for(NbtElement entry : getNbtList(inventoryType)) {
            if(!(entry instanceof NbtCompound itemNbt)) continue;
            int slot = inventoryType.fromSavedSlot(itemNbt.getByte("Slot"));
            if(slot < 0) continue;

            String id = itemNbt.getString("id");
            int count = itemNbt.getByte(KEY_OF_COUNT);
            NbtCompound nbt = itemNbt.getCompound(KEY_OF_NBT);
            items.set(slot, new YTPanelItemStack(slot, id, count, nbt.isEmpty() ? null : nbt.toString()));
        }
        return items;
    }

    @Override
    public void setItems(YTPanelInventoryType inventoryType, List<YTPanelItemStack> items) throws CommandSyntaxException {
        NbtList nbtList = getNbtList(inventoryType);

        try {
            for(int i = nbtList.size() - 1; i >= 0; i--) {
                NbtCompound savedItemNbt = nbtList.getCompound(i);
                if(inventoryType.fromSavedSlot(savedItemNbt.getByte("Slot")) >= 0) nbtList.remove(i);
            }

            for(YTPanelItemStack item : items) {
                if(item == null || item.isEmpty() || item.slot() < 0 || item.slot() >= inventoryType.getSize()) continue;
                nbtList.add(toNbt(inventoryType, item));
            }
            saveSection(inventoryType);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected boolean updateListSlot(NbtList items, int savedSlot, NbtCompound replacement) {
        boolean changed = false;
        for(int i = items.size() - 1; i >= 0; i--) {
            if(!(items.get(i) instanceof NbtCompound current)) continue;
            if(current.getByte("Slot") != savedSlot) continue;
            if(replacement == null) {
                items.remove(i);
                changed = true;
                continue;
            }

            if(Objects.equals(current.get("id"), replacement.get("id"))) {
                changed = updateItemData(current, replacement);
            } else {
                items.set(i, replacement);
                changed = true;
            }
            // The last entry wins on load. Remove any older entries for the same slot.
            replacement = null;
        }
        if(replacement == null) return changed;
        items.add(replacement);
        return true;
    }

    @Override
    protected NbtCompound toNbt(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws CommandSyntaxException {
        NbtCompound itemNbt = new NbtCompound();
        itemNbt.putByte("Slot", (byte) inventoryType.toSavedSlot(item.slot()));
        itemNbt.putString("id", item.id());
        itemNbt.putByte(KEY_OF_COUNT, (byte) item.count());
        if(item.snbt() != null) {
            itemNbt.put(KEY_OF_NBT, StringNbtReader.parse(item.snbt()));
        }
        return itemNbt;
    }
}
