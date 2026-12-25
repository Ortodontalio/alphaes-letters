package com.ortodontalio.alphaesletters.handlers.slots;

import com.ortodontalio.alphaesletters.tags.AlphaesTags;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class DMResourceSlot extends Slot {
    public DMResourceSlot(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y, Section.INPUT);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.is(AlphaesTags.Items.CONCRETE_POWDER_BLOCKS) ||
                stack.is(AlphaesTags.Items.LETTER_POWDER_BLOCKS) ||
                stack.is(AlphaesTags.Items.CONCRETE_WITH_BARS_BLOCKS);
    }

}
