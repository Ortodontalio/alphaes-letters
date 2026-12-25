package com.ortodontalio.alphaesletters.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import static com.ortodontalio.alphaesletters.common.HasColor.COLOR;

public record MultiColorTint() implements ItemTintSource {
    public static final MapCodec<MultiColorTint> CODEC = MapCodec.unit(new MultiColorTint());

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity user) {
        var component = stack.get(DataComponents.BLOCK_STATE);
        if (component == null) {
            return MapColor.DYE_TO_DEFAULT_COLOR.pick(DyeColor.WHITE).calculateARGBColor(MapColor.Brightness.HIGH);
        }

        var color = component.get(COLOR);
        return color != null
                ? MapColor.DYE_TO_DEFAULT_COLOR.pick(color).calculateARGBColor(MapColor.Brightness.HIGH)
                : MapColor.DYE_TO_DEFAULT_COLOR.pick(DyeColor.WHITE).calculateARGBColor(MapColor.Brightness.HIGH);
    }

    @Override
    public @NonNull MapCodec<? extends ItemTintSource> type() {
        return CODEC;
    }
}
