package com.ortodontalio.alphaesletters.mixin;

import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StonecutterMenu.class)
public class StonecutterMenuMixin {

    @Shadow
    @Final
    public Container container;
    @Shadow
    @Final
    Slot resultSlot;

    @Inject(method = "setupResultSlot", at = @At("RETURN"))
    private void onSetupResultSlot(int index, CallbackInfo ci) {
        ItemStack input = container.getItem(0);
        ItemStack result = resultSlot.getItem();
        if (input.isEmpty() || result.isEmpty()) return;
        if (!(result.getItem() instanceof BlockItem)) return;
        DyeColor color = AlphaesUtils.getConcreteColor(input);
        if (color == null) return;
        if (!AlphaesUtils.isLetterBlock(result.getItem())) return;
        BlockItemStateProperties props = result.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        props = props.with(LetterBasic.COLOR, color);
        result.set(DataComponents.BLOCK_STATE, props);
        resultSlot.set(result);
    }
}
