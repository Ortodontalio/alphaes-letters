package com.ortodontalio.alphaesletters.mixin;

import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(StonecutterScreen.class)
public class StonecutterScreenMixin {

    @ModifyArg(method = "extractRecipes",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;" +
                    "item(Lnet/minecraft/world/item/ItemStack;II)V"))
    private ItemStack colorizeRecipeDisplay(ItemStack stack) {
        return applyConcreteColor(stack);
    }

    @ModifyArg(method = "extractTooltip",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;" +
                            "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;" +
                            "Lnet/minecraft/world/item/ItemStack;II)V"),
            index = 1)
    private ItemStack colorizeTooltipDisplay(ItemStack stack) {
        return applyConcreteColor(stack);
    }

    @Unique
    private ItemStack applyConcreteColor(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
            return stack;
        }
        if (!AlphaesUtils.isLetterBlock(stack.getItem())) {
            return stack;
        }
        StonecutterScreen self = (StonecutterScreen) (Object) this;
        ItemStack input = self.getMenu().container.getItem(0);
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
}
