package com.ortodontalio.alphaesletters;

import com.mojang.brigadier.arguments.BoolArgumentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.util.Identifier;
import net.minecraft.world.rule.GameRule;
import net.minecraft.world.rule.GameRuleCategory;
import net.minecraft.world.rule.GameRuleType;
import net.minecraft.world.rule.GameRuleVisitor;

public final class AlphaesGameRules {
    public static final GameRule<Boolean> EXFOLIATION_GR = new GameRule<>(
            GameRuleCategory.UPDATES,
            GameRuleType.BOOL,
            BoolArgumentType.bool(),
            GameRuleVisitor::visitBoolean,
            com.mojang.serialization.Codec.BOOL,
            b -> b ? 1 : 0,
            true,
            FeatureSet.empty()
    );

    public static void registerAll() {
        Registry.register(Registries.GAME_RULE,
                Identifier.of(AlphaesLetters.MOD_ID, "exfoliation_enabled"),
                EXFOLIATION_GR);
    }
}
