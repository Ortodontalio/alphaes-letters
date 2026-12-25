package com.ortodontalio.alphaesletters.common;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;

public interface HasColor {
    EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class, DyeColor.values());

    default int getColor(BlockState state) {
        return MapColor.DYE_TO_DEFAULT_COLOR.pick(state.getValue(COLOR)).calculateARGBColor(MapColor.Brightness.HIGH);
    }
}
