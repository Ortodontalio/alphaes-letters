package com.ortodontalio.alphaesletters.handlers.slots;

import com.ortodontalio.alphaesletters.tags.AlphaesTags;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class DMFarbaSlot extends Slot {

    public DMFarbaSlot(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y, Section.CONTAINER);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.is(AlphaesTags.Items.FARBA_ITEMS);
    }
}
