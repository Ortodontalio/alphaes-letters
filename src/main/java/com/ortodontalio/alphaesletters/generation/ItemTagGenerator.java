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
        valueLookupBuilder(AlphaesTags.Items.CONCRETE_POWDER_BLOCKS)
                .add(AlphaesUtils.getAllConcretePowders());
        valueLookupBuilder(AlphaesTags.Items.LETTER_POWDER_BLOCKS)
                .add(AlphaesUtils.getAllLetterPowdersBlockItems());
        valueLookupBuilder(AlphaesTags.Items.LETTER_CONCRETE_BLOCKS)
                .add(AlphaesUtils.getAllLetterConcretesBlockItems());
        valueLookupBuilder(AlphaesTags.Items.LETTER_EXFOLIATED_CONCRETE_BLOCKS)
                .add(AlphaesUtils.getAllLetterExfoliatedConcretesBlockItems());
        valueLookupBuilder(AlphaesTags.Items.CONCRETE_WITH_BARS_BLOCKS)
                .add(AlphaesUtils.getAllConcretesWithBarsBlockItems());
        valueLookupBuilder(AlphaesTags.Items.AXES)
                .add(Items.WOODEN_AXE)
                .add(Items.STONE_AXE)
                .add(Items.IRON_AXE)
                .add(Items.GOLDEN_AXE)
                .add(Items.DIAMOND_AXE)
                .add(Items.NETHERITE_AXE);
        valueLookupBuilder(AlphaesTags.Items.FARBA_ITEMS)
                .add(AlphaesUtils.getAllDyes());
        valueLookupBuilder(AlphaesTags.Items.HOES)
                .add(Items.WOODEN_HOE)
                .add(Items.STONE_HOE)
                .add(Items.IRON_HOE)
                .add(Items.GOLDEN_HOE)
                .add(Items.DIAMOND_HOE)
                .add(Items.NETHERITE_HOE);
        valueLookupBuilder(AlphaesTags.Items.LETTERS)
                .add(AlphaesUtils.getAllLetterBlockItems());
    }
}
