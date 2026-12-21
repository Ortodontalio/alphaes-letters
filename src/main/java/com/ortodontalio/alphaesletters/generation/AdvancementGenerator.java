package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AdvancementGenerator extends FabricAdvancementProvider {

    public AdvancementGenerator(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @SuppressWarnings("removal")
    @Override
    public void generateAdvancement(HolderLookup.@NonNull Provider registryLookup,
                                    @NonNull Consumer<AdvancementHolder> consumer) {
        BlockItem[] letterBlocks = AlphaesUtils.getAllLetterBlockItems();

        Advancement.Builder builder = Advancement.Builder.advancement()
                .parent(Identifier.fromNamespaceAndPath("minecraft", "story/iron_tools"))
                .display(
                        letterBlocks[0],
                        Component.translatable("advancement.alphaesletters.all_letters.title"),
                        Component.translatable("advancement.alphaesletters.all_letters.description"),
                        null,
                        AdvancementType.GOAL,
                        true, true, false
                );
        for (BlockItem letterBlock : letterBlocks) {
            Block block = letterBlock.getBlock();
            String criterionName = "has_" + BuiltInRegistries.BLOCK.getKey(block).getPath();
            builder.addCriterion(criterionName, InventoryChangeTrigger.TriggerInstance.hasItems(block));
        }
        AdvancementHolder allLetters = builder.build(
                Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "all_letters")
        );
        consumer.accept(allLetters);
    }

    @Override
    public @NonNull String getName() {
        return "OpenLetters Advancements";
    }
}
