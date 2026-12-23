package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.tech.TechBlocks;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public class BlockTagGenerator extends FabricTagsProvider.BlockTagsProvider {

    public BlockTagGenerator(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider arg) {
        builder(BlockTags.FENCES)
                .add(TechBlocks.IRON_FENCE.builtInRegistryHolder().key());
        builder(BlockTags.FENCE_GATES)
                .add(TechBlocks.IRON_FENCE_GATE.builtInRegistryHolder().key());
        var needsIronTool = builder(BlockTags.NEEDS_IRON_TOOL);
        Arrays.stream(AlphaesUtils.getAllSolidBlocks())
                .forEach(b -> needsIronTool.add(b.builtInRegistryHolder().key()));
        var mineablePickaxe = builder(BlockTags.MINEABLE_WITH_PICKAXE);
        Arrays.stream(AlphaesUtils.getAllSolidBlocks())
                .forEach(b -> mineablePickaxe.add(b.builtInRegistryHolder().key()));
        var mineableShovel = builder(BlockTags.MINEABLE_WITH_SHOVEL);
        Arrays.stream(AlphaesUtils.getAllLetterPowders())
                .forEach(b -> mineableShovel.add(b.builtInRegistryHolder().key()));
        builder(BlockTags.MINEABLE_WITH_AXE)
                .add(TechBlocks.STRIKETHROUGH_BLOCK.builtInRegistryHolder().key());
    }
}
