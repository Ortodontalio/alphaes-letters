package com.ortodontalio.alphaesletters;

import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;

public final class AlphaesGameRules {
    public static final GameRule<Boolean> EXFOLIATION_GR = new GameRule<>(
            GameRuleCategory.UPDATES,
            GameRuleType.BOOL,
            BooleanArgument.INSTANCE,
            GameRuleTypeVisitor::visitBoolean,
            com.mojang.serialization.Codec.BOOL,
            b -> b ? 1 : 0,
            true,
            FeatureFlagSet.of()
    );

    public static void registerAll() {
        Registry.register(BuiltInRegistries.GAME_RULE,
                Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "exfoliation_enabled"),
                EXFOLIATION_GR);
    }
}
