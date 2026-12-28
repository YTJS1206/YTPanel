package net.ytpanel.common;

import net.ytpanel.utils.Utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public interface YTPanelInventory {
    default int getSize(YTPanelInventoryType inventoryType) {
        return inventoryType.getSize();
    }

    List<YTPanelItemStack> getItems(YTPanelInventoryType inventoryType);
    void setItems(YTPanelInventoryType inventoryType, List<YTPanelItemStack> items) throws Exception;

    /**
     * Updates one logical slot or clears it when the supplied stack is empty.
     * Offline implementations preserve other slots and, when editing the same item ID,
     * any saved root fields outside the stack's quantity and editable NBT.
     */
    void setItem(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws Exception;

    default YTPanelItemStack getItem(YTPanelInventoryType inventoryType, int slot) {
        for(YTPanelItemStack item : getItems(inventoryType)) {
            if(item.slot() == slot) return item;
        }
        return new YTPanelItemStack(slot, "minecraft:air", 0, null);
    }

    default String getHash() {
        StringBuilder sb = new StringBuilder();
        for(YTPanelInventoryType inventoryType : YTPanelInventoryType.values()) {
            List<YTPanelItemStack> items = new ArrayList<>(getItems(inventoryType));
            items.sort(Comparator.comparingInt(YTPanelItemStack::slot));
            sb.append(inventoryType.getName()).append('{');
            for(YTPanelItemStack item : items) {
                sb.append(item.slot()).append('|')
                  .append(item.id() == null ? "" : item.id()).append('|')
                  .append(item.count()).append('|')
                  .append(item.snbt() == null ? "" : item.snbt())
                  .append(';');
            }
            sb.append('}');
        }
        return Utils.md5(sb.toString());
    }

    default HashMap<String, Object> serialize() {
        HashMap<String, Object> data = new HashMap<>();
        data.put("hash", getHash());
        for(YTPanelInventoryType inventoryType : YTPanelInventoryType.values()) {
            HashMap<String, Object> inventoryData = new HashMap<>();
            inventoryData.put("size", getSize(inventoryType));
            inventoryData.put("items", getItems(inventoryType));
            data.put(inventoryType.getName(), inventoryData);
        }
        return data;
    }

    static List<YTPanelItemStack> createEmptyItems(YTPanelInventoryType inventoryType) {
        List<YTPanelItemStack> items = new ArrayList<>(inventoryType.getSize());
        for(int slot = 0; slot < inventoryType.getSize(); slot++) {
            items.add(new YTPanelItemStack(slot, "minecraft:air", 0, null));
        }
        return items;
    }

    record YTPanelItemStack(int slot, String id, int count, String snbt) {
        public YTPanelItemStack {
            if(isEmpty(id, count)) {
                id = "minecraft:air";
                count = 0;
                snbt = null;
            }
        }

        public boolean isEmpty() {
            return isEmpty(id, count);
        }

        public static boolean isEmpty(String id, int count) {
            return count <= 0 || id == null || id.isEmpty() || id.equals("minecraft:air");
        }
    }
}
