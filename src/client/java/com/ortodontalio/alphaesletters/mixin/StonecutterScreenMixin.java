package com.ortodontalio.alphaesletters.mixin;

import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StonecutterScreen.class)
public class StonecutterScreenMixin {

    @Shadow
    private ItemStack inputStack;

    @ModifyVariable(method = "lambda$initButtons$3", at = @At("LOAD"), argsOnly = true, name = "itemStack")
    private ItemStack colorizeTooltip(ItemStack itemStack) {
        return applyConcreteColor(itemStack);
    }

    @ModifyArg(method = "initButtons", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/IconRadioButton$ItemIcon;<init>(Lnet/minecraft/world/item/ItemStack;)V"))
    private ItemStack colorizeButtonIcon(ItemStack stack) {
        return applyConcreteColor(stack);
    }

    @Unique
    private ItemStack applyConcreteColor(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
            return stack;
        }
        if (!AlphaesUtils.isLetterBlock(stack.getItem())) {
            return stack;
        }

        ItemStack input = getInputItem();
        if (input.isEmpty()) {
            return stack;
        }

        DyeColor color = AlphaesUtils.getConcreteColor(input);
        if (color == null) {
            return stack;
        }

        BlockItemStateProperties props = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        props = props.with(LetterBasic.COLOR, color);
        ItemStack colored = stack.copy();
        colored.set(DataComponents.BLOCK_STATE, props);
        return colored;
    }

    @Unique
    private ItemStack getInputItem() {
        @SuppressWarnings("unchecked")
        StonecutterMenu menu = ((MenuAccess<StonecutterMenu>) this).getMenu();
        return menu.getSlot(0).getItem();
    }
}
