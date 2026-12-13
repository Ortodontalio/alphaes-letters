package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.tech.TechBlocks;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;

import java.util.concurrent.CompletableFuture;

public class BlockTagGenerator extends FabricTagProvider.BlockTagProvider {

    public BlockTagGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup arg) {
        valueLookupBuilder(BlockTags.FENCES)
                .add(TechBlocks.IRON_FENCE);
        valueLookupBuilder(BlockTags.FENCE_GATES)
                .add(TechBlocks.IRON_FENCE_GATE);
        valueLookupBuilder(BlockTags.NEEDS_IRON_TOOL)
                .add(AlphaesUtils.getAllSolidBlocks());
        valueLookupBuilder(BlockTags.PICKAXE_MINEABLE)
                .add(AlphaesUtils.getAllSolidBlocks());
        valueLookupBuilder(BlockTags.SHOVEL_MINEABLE)
                .add(AlphaesUtils.getAllLetterPowders());
        valueLookupBuilder(BlockTags.AXE_MINEABLE)
                .add(TechBlocks.STRIKETHROUGH_BLOCK);
    }
}
