package net.ytpanel.forge_helper;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelInventoryType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public abstract class BaseForgeOfflineInventory implements YTPanelInventory {
    protected final Path playerDataPath;
    protected CompoundTag nbt;
    protected ListTag nbtList;
    protected ListTag enderNbtList;
    protected CompoundTag equipmentNbt;

    protected final String KEY_OF_COUNT = keyOfCount();
    protected final String KEY_OF_NBT = keyOfNBT();

    protected BaseForgeOfflineInventory(Path playerDataPath) {
        this.playerDataPath = playerDataPath;
    }

    protected abstract String keyOfCount();
    protected abstract String keyOfNBT();

    protected abstract void saveNbt() throws IOException;
    protected abstract CompoundTag toNbt(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws CommandSyntaxException;
    protected abstract boolean updateListSlot(ListTag items, int savedSlot, CompoundTag replacement);
    protected abstract boolean updateItemData(CompoundTag current, CompoundTag replacement);

    protected final ListTag getNbtList(YTPanelInventoryType inventoryType) {
        return inventoryType == YTPanelInventoryType.ENDER_CHEST ? enderNbtList : nbtList;
    }

    @Override
    public final void setItem(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws CommandSyntaxException, IOException {
        Objects.checkIndex(item.slot(), inventoryType.getSize());
        CompoundTag replacement = item.isEmpty() ? null : toNbt(inventoryType, item);
        boolean changed;
        if(inventoryType == YTPanelInventoryType.EQUIPMENTS && equipmentNbt != null) {
            changed = updateEquipmentSlot(YTPanelInventoryType.getEquipmentSlotName(item.slot()), replacement);
        } else {
            changed = updateListSlot(getNbtList(inventoryType), inventoryType.toSavedSlot(item.slot()), replacement);
        }
        if(changed) saveSection(inventoryType);
    }

    protected final void saveSection(YTPanelInventoryType inventoryType) throws IOException {
        if(inventoryType == YTPanelInventoryType.EQUIPMENTS && equipmentNbt != null) {
            nbt.put("equipment", equipmentNbt);
        } else if(inventoryType == YTPanelInventoryType.ENDER_CHEST) {
            nbt.put("EnderItems", enderNbtList);
        } else {
            nbt.put("Inventory", nbtList);
        }
        saveNbt();
    }

    private boolean updateEquipmentSlot(String slotName, CompoundTag replacement) {
        Tag saved = equipmentNbt.get(slotName);
        if(replacement == null) {
            if(saved == null) return false;
            equipmentNbt.remove(slotName);
        } else if(saved instanceof CompoundTag current && Objects.equals(current.get("id"), replacement.get("id"))) {
            return updateItemData(current, replacement);
        } else {
            equipmentNbt.put(slotName, replacement);
        }
        return true;
    }
}
