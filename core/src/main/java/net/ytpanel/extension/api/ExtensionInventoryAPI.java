package net.ytpanel.extension.api;

import cn.ytpanel.api.player.InventoryAPI;
import cn.ytpanel.api.player.InventoryItem;
import cn.ytpanel.api.player.InventoryType;
import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelInventoryType;
import net.ytpanel.extension.ExtensionContext;

import java.util.*;

public final class ExtensionInventoryAPI implements InventoryAPI {
    private final ExtensionContext ctx;
    private final UUID uuid;

    ExtensionInventoryAPI(ExtensionContext ctx, UUID uuid) {
        this.ctx = Objects.requireNonNull(ctx, "ctx");
        this.uuid = Objects.requireNonNull(uuid, "uuid");
    }

    @Override
    public int getSize(InventoryType inventoryType) {
        Objects.requireNonNull(inventoryType, "inventoryType");
        return ctx.call("get inventory size", () -> inventory().getSize(toCommonType(inventoryType)));
    }

    @Override
    public List<InventoryItem> getItems(InventoryType inventoryType) {
        Objects.requireNonNull(inventoryType, "inventoryType");
        return ctx.call("get inventory items", () -> {
            List<InventoryItem> items = new ArrayList<>();
            for(YTPanelInventory.YTPanelItemStack item : inventory().getItems(toCommonType(inventoryType))) {
                items.add(toPublicItem(item));
            }
            return Collections.unmodifiableList(items);
        });
    }

    @Override
    public InventoryItem getItem(InventoryType inventoryType, int slot) {
        Objects.requireNonNull(inventoryType, "inventoryType");
        return ctx.call("get inventory item", () -> {
            YTPanelInventory inventory = inventory();
            YTPanelInventoryType commonType = toCommonType(inventoryType);
            validateSlot(inventory, commonType, slot);
            return toPublicItem(inventory.getItem(commonType, slot));
        });
    }

    @Override
    public void setItems(InventoryType inventoryType, List<InventoryItem> items) {
        Objects.requireNonNull(inventoryType, "inventoryType");
        Objects.requireNonNull(items, "items");
        List<InventoryItem> itemSnapshot = new ArrayList<>(items);

        ctx.run("set inventory items", () -> {
            YTPanelInventory inventory = inventory();
            YTPanelInventoryType commonType = toCommonType(inventoryType);
            Set<Integer> slots = new HashSet<>();
            List<YTPanelInventory.YTPanelItemStack> commonItems = new ArrayList<>(itemSnapshot.size());
            for(InventoryItem item : itemSnapshot) {
                Objects.requireNonNull(item, "item");
                validateSlot(inventory, commonType, item.getSlot());
                if(!slots.add(item.getSlot())) {
                    throw new IllegalArgumentException("Duplicate inventory slot: " + item.getSlot());
                }
                commonItems.add(toCommonItem(item));
            }
            inventory.setItems(commonType, commonItems);
        });
    }

    @Override
    public void setItem(InventoryType inventoryType, InventoryItem item) {
        Objects.requireNonNull(inventoryType, "inventoryType");
        Objects.requireNonNull(item, "item");
        ctx.run("set inventory item", () -> {
            YTPanelInventory inventory = inventory();
            YTPanelInventoryType commonType = toCommonType(inventoryType);
            validateSlot(inventory, commonType, item.getSlot());
            inventory.setItem(commonType, toCommonItem(item));
        });
    }

    private YTPanelInventory inventory() {
        return ctx.getPlayer(uuid).getInventory();
    }

    private static void validateSlot(YTPanelInventory inventory, YTPanelInventoryType inventoryType, int slot) {
        if(slot < 0 || slot >= inventory.getSize(inventoryType)) {
            throw new IllegalArgumentException("Inventory slot is out of range: " + slot);
        }
    }

    private static YTPanelInventoryType toCommonType(InventoryType inventoryType) {
        return switch(inventoryType) {
            case MAIN -> YTPanelInventoryType.MAIN;
            case EQUIPMENTS -> YTPanelInventoryType.EQUIPMENTS;
            case ENDER_CHEST -> YTPanelInventoryType.ENDER_CHEST;
        };
    }

    private static InventoryItem toPublicItem(YTPanelInventory.YTPanelItemStack item) {
        return new InventoryItem(item.slot(), item.id(), Math.max(0, item.count()), item.snbt());
    }

    private static YTPanelInventory.YTPanelItemStack toCommonItem(InventoryItem item) {
        return new YTPanelInventory.YTPanelItemStack(
                item.getSlot(),
                item.getId(),
                item.getCount(),
                item.getSnbt().orElse(null)
        );
    }
}
