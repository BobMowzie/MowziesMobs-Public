package com.bobmowzie.mowziesmobs.server.inventory;

import net.minecraft.util.Prediction;
import com.bobmowzie.mowziesmobs.server.entity.MowzieEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class ContainerTradeBase extends AbstractContainerMenu {
    protected final MowzieEntity tradingMob;
    protected final Container inventory;
    protected final Player player;
    private int numCustomSlots;

    public ContainerTradeBase(MenuType<?> menuType, int id, MowzieEntity tradingMob, Container inventory, Inventory playerInv) {
        super(menuType, id);
        this.tradingMob = tradingMob;
        this.inventory = inventory;
        this.player = playerInv.player;
        addCustomSlots(playerInv);
        numCustomSlots = this.slots.size();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    protected void addCustomSlots(Inventory playerInv) {

    }

    @Override
    public boolean stillValid(Player player) {
        return tradingMob != null && inventory.stillValid(player) && tradingMob.isAlive() && tradingMob.distanceTo(player) < 8;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        int playerHotbarStart = numCustomSlots + 27;
        int playerInventoryEnd = numCustomSlots + 36;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack contained = slot.getItem();
            stack = contained.copy();
            if (index == numCustomSlots - 1) {
                if (!moveItemStackTo(contained, numCustomSlots, playerInventoryEnd, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(contained, stack);
            } else if (index != 0) {
                if (index >= numCustomSlots && index < playerHotbarStart) {
                    if (!moveItemStackTo(contained, playerHotbarStart, playerInventoryEnd, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= playerHotbarStart && index < playerInventoryEnd && !moveItemStackTo(contained, numCustomSlots, playerHotbarStart, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(contained, numCustomSlots, playerInventoryEnd, false)) {
                return ItemStack.EMPTY;
            }
            if (contained.getCount() == 0) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (contained.getCount() == stack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, contained);
        }
        return stack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        returnItems();
    }

    public void returnItems() {
        if (!player.level().isClientSide()) {
            if (!player.isAlive() || player instanceof ServerPlayer && ((ServerPlayer)player).hasDisconnected()) {
                ItemStack itemstack = inventory.removeItemNoUpdate(0);
                if (!itemstack.isEmpty()) {
                    player.drop(itemstack, false, Prediction.SERVER_ONLY);
                }

                itemstack = inventory.removeItemNoUpdate(1);
                if (!itemstack.isEmpty()) {
                    player.drop(itemstack, false, Prediction.SERVER_ONLY);
                }
            } else if (player instanceof ServerPlayer) {
                ItemStack stack = inventory.removeItemNoUpdate(0);
                if (stack != ItemStack.EMPTY) {
                    player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
                }
            }
        }
    }

    public MowzieEntity getTradingMob() {
        return tradingMob;
    }

    public Container getInventory() {
        return inventory;
    }
}