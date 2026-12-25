package com.ortodontalio.alphaesletters.client;

import com.ortodontalio.alphaesletters.AlphaesLetters;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public final class TintRegistries {
    private static final Identifier MULTI_COLOR_TINT_ID =
            Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "multi_color_tint");

    public static void registerAll() {
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, MULTI_COLOR_TINT_ID, MultiColorTint.CODEC);
    }
}
