package com.ortodontalio.alphaesletters.handlers.slots;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

public class DMFuelSlot extends Slot {
    public DMFuelSlot(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y, Section.FUEL);
    }

    @Override
    public boolean mayPlace(@NonNull ItemStack stack) {
        return DMFuelSlot.isBucket(stack);
    }

    @Override
    public int getMaxStackSize(@NonNull ItemStack stack) {
        return DMFuelSlot.isBucket(stack) ? 1 : super.getMaxStackSize(stack);
    }

    public static boolean isBucket(ItemStack stack) {
        return stack.is(Items.WATER_BUCKET);
    }
}
