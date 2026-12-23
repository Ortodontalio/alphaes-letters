package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.tags.AlphaesTags;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class ItemTagGenerator extends FabricTagsProvider.ItemTagsProvider {

    public ItemTagGenerator(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider arg) {
        var concretePowderBlocks = builder(AlphaesTags.Items.CONCRETE_POWDER_BLOCKS);
        for (var item : AlphaesUtils.getAllConcretePowders()) {
            concretePowderBlocks.add(AlphaesUtils.keyOf(item));
        }
        var letterPowderBlocks = builder(AlphaesTags.Items.LETTER_POWDER_BLOCKS);
        for (var item : AlphaesUtils.getAllLetterPowdersBlockItems()) {
            letterPowderBlocks.add(AlphaesUtils.keyOf(item));
        }
        var letterConcreteBlocks = builder(AlphaesTags.Items.LETTER_CONCRETE_BLOCKS);
        for (var item : AlphaesUtils.getAllLetterConcretesBlockItems()) {
            letterConcreteBlocks.add(AlphaesUtils.keyOf(item));
        }
        var letterExfoliatedConcreteBlocks = builder(AlphaesTags.Items.LETTER_EXFOLIATED_CONCRETE_BLOCKS);
        for (var item : AlphaesUtils.getAllLetterExfoliatedConcretesBlockItems()) {
            letterExfoliatedConcreteBlocks.add(AlphaesUtils.keyOf(item));
        }
        var concreteWithBarsBlocks = builder(AlphaesTags.Items.CONCRETE_WITH_BARS_BLOCKS);
        for (var item : AlphaesUtils.getAllConcretesWithBarsBlockItems()) {
            concreteWithBarsBlocks.add(AlphaesUtils.keyOf(item));
        }
        builder(AlphaesTags.Items.AXES)
                .add(AlphaesUtils.keyOf(Items.WOODEN_AXE))
                .add(AlphaesUtils.keyOf(Items.STONE_AXE))
                .add(AlphaesUtils.keyOf(Items.IRON_AXE))
                .add(AlphaesUtils.keyOf(Items.GOLDEN_AXE))
                .add(AlphaesUtils.keyOf(Items.DIAMOND_AXE))
                .add(AlphaesUtils.keyOf(Items.NETHERITE_AXE));
        var farbaItems = builder(AlphaesTags.Items.FARBA_ITEMS);
        for (var item : AlphaesUtils.getAllDyes()) {
            farbaItems.add(AlphaesUtils.keyOf(item));
        }
        builder(AlphaesTags.Items.HOES)
                .add(AlphaesUtils.keyOf(Items.WOODEN_HOE))
                .add(AlphaesUtils.keyOf(Items.STONE_HOE))
                .add(AlphaesUtils.keyOf(Items.IRON_HOE))
                .add(AlphaesUtils.keyOf(Items.GOLDEN_HOE))
                .add(AlphaesUtils.keyOf(Items.DIAMOND_HOE))
                .add(AlphaesUtils.keyOf(Items.NETHERITE_HOE));
        var letters = builder(AlphaesTags.Items.LETTERS);
        for (var item : AlphaesUtils.getAllLetterBlockItems()) {
            letters.add(AlphaesUtils.keyOf(item));
        }
    }
}
