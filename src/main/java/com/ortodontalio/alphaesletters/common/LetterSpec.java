package com.ortodontalio.alphaesletters.common;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;

import java.util.Locale;

public interface LetterSpec extends StringRepresentable {
    String name();

    Block getBlock();

    @Override
    default @NonNull String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
