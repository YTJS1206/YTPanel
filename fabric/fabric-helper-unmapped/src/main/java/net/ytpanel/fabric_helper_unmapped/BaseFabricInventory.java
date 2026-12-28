package net.ytpanel.fabric_helper_unmapped;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.ytpanel.common.YTPanelInventory;
import net.ytpanel.common.YTPanelInventoryType;

import java.util.Arrays;
import java.util.List;

public abstract class BaseFabricInventory implements YTPanelInventory {
    protected final ServerPlayer player;

    public BaseFabricInventory(ServerPlayer player) {
        this.player = player;
    }

    protected abstract String itemToId(Item item);
    protected abstract Item idToItem(String id);

    protected ItemStack getItemStack(YTPanelInventoryType inventoryType, int slot) {
        if(inventoryType == YTPanelInventoryType.ENDER_CHEST) {
            return player.getEnderChestInventory().getItem(slot);
        }
        return player.getInventory().getItem(inventoryType == YTPanelInventoryType.EQUIPMENTS ? equipmentSlot(slot) : slot);
    }

    @Override
    public void setItems(YTPanelInventoryType inventoryType, List<YTPanelItemStack> items) throws CommandSyntaxException {
        ItemStack[] stacks = new ItemStack[getSize(inventoryType)];
        Arrays.fill(stacks, ItemStack.EMPTY);
        for(YTPanelItemStack item : items) {
            if(item == null || item.slot() < 0 || item.slot() >= stacks.length) continue;
            stacks[item.slot()] = toItemStack(item);
        }

        for(int slot = 0; slot < stacks.length; slot++) {
            setItemStack(inventoryType, slot, stacks[slot]);
        }
    }

    @Override
    public void setItem(YTPanelInventoryType inventoryType, YTPanelItemStack item) throws CommandSyntaxException {
        setItemStack(inventoryType, item.slot(), toItemStack(item));
    }

    private void setItemStack(YTPanelInventoryType inventoryType, int slot, ItemStack item) {
        if(inventoryType == YTPanelInventoryType.ENDER_CHEST) {
            player.getEnderChestInventory().setItem(slot, item);
            return;
        }
        player.getInventory().setItem(inventoryType == YTPanelInventoryType.EQUIPMENTS ? equipmentSlot(slot) : slot, item);
    }

    private int equipmentSlot(int slot) {
        return slot == 4 ? 40 : 39 - slot;
    }

    protected abstract ItemStack toItemStack(YTPanelItemStack item) throws CommandSyntaxException;
}
