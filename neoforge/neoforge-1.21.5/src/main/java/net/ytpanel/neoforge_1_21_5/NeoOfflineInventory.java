package net.ytpanel.neoforge_1_21_5;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.*;
import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelInventoryType;
import net.ytpanel.neoforge_helper.BaseNeoOfflineInventory;
import net.ytpanel.neoforge_helper.utils.NeoUtils;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class NeoOfflineInventory extends BaseNeoOfflineInventory implements YTPanelInventory {
    public NeoOfflineInventory(Path playerDataPath) {
        super(playerDataPath);

        try {
            nbt = NbtIo.readCompressed(playerDataPath, NbtAccounter.unlimitedHeap());
            nbtList = nbt.getListOrEmpty("Inventory");
            enderNbtList = nbt.getListOrEmpty("EnderItems");
            equipmentNbt = nbt.getCompound("equipment").orElseGet(CompoundTag::new);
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
        if(inventoryType == YTPanelInventoryType.EQUIPMENTS) return getEquipmentItems();

        List<YTPanelItemStack> items = YTPanelInventory.createEmptyItems(inventoryType);
        for(Tag entry : getNbtList(inventoryType)) {
            if(!(entry instanceof CompoundTag itemNbt)) continue;
            int slot = inventoryType.fromSavedSlot(itemNbt.getByteOr("Slot", (byte) 0));
            if(slot < 0) continue;

            String id = itemNbt.getStringOr("id", "minecraft:air");
            int count = itemNbt.getByteOr(KEY_OF_COUNT, (byte) 0);
            Optional<CompoundTag> nbt = itemNbt.getCompound(KEY_OF_NBT);
            items.set(slot, new YTPanelItemStack(slot, id, count, nbt.map(CompoundTag::toString).orElse(null)));
        }
        return items;
    }

    @Override
    public void setItems(YTPanelInventoryType inventoryType, List<YTPanelItemStack> items) throws CommandSyntaxException {
        if(inventoryType == YTPanelInventoryType.EQUIPMENTS) {
            try {
                for(int slot = 0; slot < inventoryType.getSize(); slot++) {
                    equipmentNbt.remove(YTPanelInventoryType.getEquipmentSlotName(slot));
                }
                for(YTPanelItemStack item : items) {
                    if(item == null || item.isEmpty() || item.slot() < 0 || item.slot() >= inventoryType.getSize()) continue;
                    equipmentNbt.put(YTPanelInventoryType.getEquipmentSlotName(item.slot()), toNbt(inventoryType, item));
                }
                saveSection(inventoryType);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        ListTag nbtList = getNbtList(inventoryType);

        try {
            for(int i = nbtList.size() - 1; i >= 0; i--) {
                CompoundTag savedItemNbt = nbtList.getCompoundOrEmpty(i);
                if(inventoryType.fromSavedSlot(savedItemNbt.getByteOr("Slot", (byte) 0)) >= 0) nbtList.remove(i);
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
    protected boolean updateListSlot(ListTag items, int savedSlot, CompoundTag replacement) {
        boolean changed = false;
        for(int i = items.size() - 1; i >= 0; i--) {
            if(!(items.get(i) instanceof CompoundTag current)) continue;
            if(current.getByteOr("Slot", (byte) 0) != savedSlot) continue;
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
    protected boolean updateItemData(CompoundTag current, CompoundTag replacement) {
        NumericTag count = (NumericTag) replacement.get(KEY_OF_COUNT);
        boolean countChanged = !(current.get(KEY_OF_COUNT) instanceof NumericTag savedCount)
                || savedCount.intValue() != count.intValue();
        if(countChanged) current.put(KEY_OF_COUNT, count);

        Tag data = replacement.get(KEY_OF_NBT);
        if(Objects.equals(current.get(KEY_OF_NBT), data)) return countChanged;
        if(data == null) current.remove(KEY_OF_NBT);
        else current.put(KEY_OF_NBT, data);
        return true;
    }

    @Override
    protected CompoundTag toNbt(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws CommandSyntaxException {
        CompoundTag itemNbt = new CompoundTag();
        if(inventoryType != YTPanelInventoryType.EQUIPMENTS) {
            itemNbt.putByte("Slot", (byte) inventoryType.toSavedSlot(item.slot()));
        }
        itemNbt.putString("id", item.id());
        itemNbt.putByte(KEY_OF_COUNT, (byte) item.count());
        if(item.snbt() != null) {
            itemNbt.put(KEY_OF_NBT, TagParser.parseCompoundFully(item.snbt()));
        }
        return itemNbt;
    }

    private List<YTPanelItemStack> getEquipmentItems() {
        List<YTPanelItemStack> items = YTPanelInventory.createEmptyItems(YTPanelInventoryType.EQUIPMENTS);
        for(int slot = 0; slot < YTPanelInventoryType.EQUIPMENTS.getSize(); slot++) {
            Optional<CompoundTag> itemNbt = equipmentNbt.getCompound(YTPanelInventoryType.getEquipmentSlotName(slot));
            if(itemNbt.isEmpty()) continue;
            CompoundTag value = itemNbt.get();
            Optional<CompoundTag> components = value.getCompound(KEY_OF_NBT);
            items.set(slot, new YTPanelItemStack(
                slot,
                value.getStringOr("id", "minecraft:air"),
                value.getByteOr(KEY_OF_COUNT, (byte) 0),
                components.map(CompoundTag::toString).orElse(null)
            ));
        }
        return items;
    }

}
