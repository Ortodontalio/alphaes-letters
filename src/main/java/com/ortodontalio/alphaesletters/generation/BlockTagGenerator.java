package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.tech.TechBlocks;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class BlockTagGenerator extends FabricTagsProvider.BlockTagsProvider {

    public BlockTagGenerator(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider arg) {
        valueLookupBuilder(BlockTags.FENCES)
                .add(TechBlocks.IRON_FENCE);
        valueLookupBuilder(BlockTags.FENCE_GATES)
                .add(TechBlocks.IRON_FENCE_GATE);
        valueLookupBuilder(BlockTags.NEEDS_IRON_TOOL)
                .add(AlphaesUtils.getAllSolidBlocks());
        valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(AlphaesUtils.getAllSolidBlocks());
        valueLookupBuilder(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(AlphaesUtils.getAllLetterPowders());
        valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE)
                .add(TechBlocks.STRIKETHROUGH_BLOCK);
    }
}
