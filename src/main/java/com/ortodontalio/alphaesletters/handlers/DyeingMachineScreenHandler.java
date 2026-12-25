package com.ortodontalio.alphaesletters.handlers;

import com.ortodontalio.alphaesletters.handlers.slots.DMFarbaSlot;
import com.ortodontalio.alphaesletters.handlers.slots.DMFuelSlot;
import com.ortodontalio.alphaesletters.handlers.slots.DMResourceSlot;
import com.ortodontalio.alphaesletters.handlers.slots.DMResultSlot;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public class DyeingMachineScreenHandler extends AbstractContainerMenu {

    private final Container inventory;
    private final ContainerData propertyDelegate;

    public DyeingMachineScreenHandler(int containerId, Inventory playerInventory, BlockPositionPayload payload) {
        this(containerId, playerInventory, createClientInventory(playerInventory, payload), new SimpleContainerData(4));
    }

    private static Container createClientInventory(Inventory playerInventory, BlockPositionPayload payload) {
        if (payload == null || payload.pos() == null) {
            return new SimpleContainer(4);
        }
        var be = playerInventory.player.level().getBlockEntity(payload.pos());
        return be instanceof Container c ? c : new SimpleContainer(4);
    }

    public DyeingMachineScreenHandler(int containerId, Inventory playerInventory, Container inventory,
                                      ContainerData delegate) {
        super(AlphaesScreenHandlers.DYEING_MACHINE_SCREEN_HANDLER, containerId);
        checkContainerSize(inventory, 4);
        this.inventory = inventory;
        inventory.startOpen(playerInventory.player);
        this.propertyDelegate = delegate;
        this.addSlot(new DMFuelSlot(inventory, 0, 42, 24));
        this.addSlot(new DMResourceSlot(inventory, 1, 42, 58));
        this.addSlot(new DMFarbaSlot(inventory, 2, 84, 41));
        this.addSlot(new DMResultSlot(inventory, 3, 134, 41));
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(delegate);
    }

    public boolean isCrafting() {
        return propertyDelegate.get(0) > 0;
    }

    public boolean hasFuel() {
        return propertyDelegate.get(2) > 0;
    }

    public int getScaledProgress() {
        int progress = this.propertyDelegate.get(0);
        int maxProgress = this.propertyDelegate.get(1);
        int progressArrowSize = 27;

        return maxProgress != 0 && progress != 0 ? progress * progressArrowSize / maxProgress : 0;
    }

    public int getScaledFuelProgress() {
        int fuelProgress = this.propertyDelegate.get(2);
        int maxFuelProgress = this.propertyDelegate.get(3);
        int fuelProgressSize = 14;

        return maxFuelProgress != 0 ? (int) (((float) fuelProgress / (float) maxFuelProgress) * fuelProgressSize) : 0;
    }

    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int invSlot) {
        ItemStack newStack;
        Slot slot = this.slots.get(invSlot);
        ItemStack originalStack = slot.getItem();
        newStack = originalStack.copy();
        if (invSlot < this.inventory.getContainerSize()) {
            if (!this.moveItemStackTo(originalStack, this.inventory.getContainerSize(), this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(originalStack, 0, this.inventory.getContainerSize(), false)) {
            return ItemStack.EMPTY;
        }

        if (originalStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return newStack;
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return this.inventory.stillValid(player);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 94 + i * 18, Slot.Section.INVENTORY));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 152, Slot.Section.HOTBAR));
        }
    }
}
