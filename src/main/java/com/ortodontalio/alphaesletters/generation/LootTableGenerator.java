package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class LootTableGenerator extends FabricBlockLootSubProvider {

    public LootTableGenerator(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        AlphaesUtils.getAllTechBlocks().forEach(this::dropSelf);
        AlphaesUtils.getAllLetterBlocks()
                .forEach(block -> add(block, LootTable.lootTable().withPool(
                        LootPool.lootPool()
                                .setRolls(Holder.direct(new ConstantValue(1)))
                                .add(LootItem.lootTableItem(block))
                                .when(Holder.direct(ExplosionCondition.survivesExplosion().build()))
                                .apply(Holder.direct(CopyBlockState.copyState(block)
                                        .copy(LetterBasic.LIT)
                                        .copy(LetterBasic.COLOR)
                                        .build()
                                ))
                )));
        Stream.concat(AlphaesUtils.getAllLetterConcretesBlocks().stream(),
                        AlphaesUtils.getAllLetterConcretesWithBarsBlocks().stream())
                .forEach(this::dropWhenSilkTouch);
    }
}
