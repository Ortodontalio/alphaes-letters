package com.ortodontalio.alphaesletters.common;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public interface HasColor {
    EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class, DyeColor.values());

    default int getColor(BlockState state) {
        return state.getValue(COLOR).getTextureDiffuseColor();
    }
}
