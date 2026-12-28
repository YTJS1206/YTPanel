package net.ytpanel.fabric_helper;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtElement;
import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelInventoryType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public abstract class BaseFabricOfflineInventory implements YTPanelInventory {
    protected final Path playerDataPath;
    protected NbtCompound nbt;
    protected NbtList nbtList;
    protected NbtList enderNbtList;
    protected NbtCompound equipmentNbt;

    protected final String KEY_OF_COUNT = keyOfCount();
    protected final String KEY_OF_NBT = keyOfNBT();

    protected BaseFabricOfflineInventory(Path playerDataPath) {
        this.playerDataPath = playerDataPath;
    }

    protected abstract String keyOfCount();
    protected abstract String keyOfNBT();

    protected abstract void saveNbt() throws IOException;
    protected abstract boolean updateListSlot(NbtList items, int savedSlot, NbtCompound replacement);
    protected abstract NbtCompound toNbt(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws CommandSyntaxException;

    protected final NbtList getNbtList(YTPanelInventoryType inventoryType) {
        return inventoryType == YTPanelInventoryType.ENDER_CHEST ? enderNbtList : nbtList;
    }

    @Override
    public final void setItem(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws CommandSyntaxException, IOException {
        Objects.checkIndex(item.slot(), inventoryType.getSize());
        NbtCompound replacement = item.isEmpty() ? null : toNbt(inventoryType, item);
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

    private boolean updateEquipmentSlot(String slotName, NbtCompound replacement) {
        NbtElement saved = equipmentNbt.get(slotName);
        if(replacement == null) {
            if(saved == null) return false;
            equipmentNbt.remove(slotName);
        } else if(saved instanceof NbtCompound current && Objects.equals(current.get("id"), replacement.get("id"))) {
            return updateItemData(current, replacement);
        } else {
            equipmentNbt.put(slotName, replacement);
        }
        return true;
    }

    protected final boolean updateItemData(NbtCompound current, NbtCompound replacement) {
        AbstractNbtNumber count = (AbstractNbtNumber) replacement.get(KEY_OF_COUNT);
        boolean countChanged = !(current.get(KEY_OF_COUNT) instanceof AbstractNbtNumber savedCount) || savedCount.intValue() != count.intValue();
        if(countChanged) current.put(KEY_OF_COUNT, count);

        NbtElement data = replacement.get(KEY_OF_NBT);
        if(Objects.equals(current.get(KEY_OF_NBT), data)) return countChanged;
        if(data == null) current.remove(KEY_OF_NBT);
        else current.put(KEY_OF_NBT, data);
        return true;
    }
}
