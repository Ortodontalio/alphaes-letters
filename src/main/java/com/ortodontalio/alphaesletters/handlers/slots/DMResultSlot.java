package com.ortodontalio.alphaesletters.handlers.slots;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public class DMResultSlot extends Slot {

    public DMResultSlot(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y, Section.RESULT);
    }

    @Override
    public boolean mayPlace(@NonNull ItemStack stack) {
        return false;
    }
}
