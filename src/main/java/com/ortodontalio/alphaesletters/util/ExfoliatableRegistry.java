package com.ortodontalio.alphaesletters.util;

import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.ortodontalio.alphaesletters.tech.TechBlocks;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.function.Supplier;

public final class ExfoliatableRegistry {
    private static Supplier<BiMap<Block, Block>> increases, decreases;
    private static Supplier<BiMap<Block, Item>> farbas;

    public static void init() {
        increases = Suppliers.memoize(() ->
                ImmutableBiMap.<Block, Block>builder()
                        .put(TechBlocks.LETTER_CONCRETE, TechBlocks.LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.WHITE_LETTER_CONCRETE, TechBlocks.WHITE_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.ORANGE_LETTER_CONCRETE, TechBlocks.ORANGE_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.MAGENTA_LETTER_CONCRETE, TechBlocks.MAGENTA_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.LIGHT_BLUE_LETTER_CONCRETE, TechBlocks.LIGHT_BLUE_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.YELLOW_LETTER_CONCRETE, TechBlocks.YELLOW_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.LIME_LETTER_CONCRETE, TechBlocks.LIME_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.PINK_LETTER_CONCRETE, TechBlocks.PINK_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.GRAY_LETTER_CONCRETE, TechBlocks.GRAY_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.LIGHT_GRAY_LETTER_CONCRETE, TechBlocks.LIGHT_GRAY_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.CYAN_LETTER_CONCRETE, TechBlocks.CYAN_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.PURPLE_LETTER_CONCRETE, TechBlocks.PURPLE_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.BROWN_LETTER_CONCRETE, TechBlocks.BROWN_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.GREEN_LETTER_CONCRETE, TechBlocks.GREEN_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.RED_LETTER_CONCRETE, TechBlocks.RED_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.BLACK_LETTER_CONCRETE, TechBlocks.BLACK_LETTER_EXFOLIATED_CONCRETE)
                        .put(TechBlocks.LETTER_EXFOLIATED_CONCRETE, TechBlocks.BLUE_CONCRETE_WITH_BARS)
                        .put(TechBlocks.WHITE_LETTER_EXFOLIATED_CONCRETE, TechBlocks.CONCRETE_WITH_BARS)
                        .put(TechBlocks.ORANGE_LETTER_EXFOLIATED_CONCRETE, TechBlocks.ORANGE_CONCRETE_WITH_BARS)
                        .put(TechBlocks.MAGENTA_LETTER_EXFOLIATED_CONCRETE, TechBlocks.MAGENTA_CONCRETE_WITH_BARS)
                        .put(TechBlocks.LIGHT_BLUE_LETTER_EXFOLIATED_CONCRETE, TechBlocks.LIGHT_BLUE_CONCRETE_WITH_BARS)
                        .put(TechBlocks.YELLOW_LETTER_EXFOLIATED_CONCRETE, TechBlocks.YELLOW_CONCRETE_WITH_BARS)
                        .put(TechBlocks.LIME_LETTER_EXFOLIATED_CONCRETE, TechBlocks.LIME_CONCRETE_WITH_BARS)
                        .put(TechBlocks.PINK_LETTER_EXFOLIATED_CONCRETE, TechBlocks.PINK_CONCRETE_WITH_BARS)
                        .put(TechBlocks.GRAY_LETTER_EXFOLIATED_CONCRETE, TechBlocks.GRAY_CONCRETE_WITH_BARS)
                        .put(TechBlocks.LIGHT_GRAY_LETTER_EXFOLIATED_CONCRETE, TechBlocks.LIGHT_GRAY_CONCRETE_WITH_BARS)
                        .put(TechBlocks.CYAN_LETTER_EXFOLIATED_CONCRETE, TechBlocks.CYAN_CONCRETE_WITH_BARS)
                        .put(TechBlocks.PURPLE_LETTER_EXFOLIATED_CONCRETE, TechBlocks.PURPLE_CONCRETE_WITH_BARS)
                        .put(TechBlocks.BROWN_LETTER_EXFOLIATED_CONCRETE, TechBlocks.BROWN_CONCRETE_WITH_BARS)
                        .put(TechBlocks.GREEN_LETTER_EXFOLIATED_CONCRETE, TechBlocks.GREEN_CONCRETE_WITH_BARS)
                        .put(TechBlocks.RED_LETTER_EXFOLIATED_CONCRETE, TechBlocks.RED_CONCRETE_WITH_BARS)
                        .put(TechBlocks.BLACK_LETTER_EXFOLIATED_CONCRETE, TechBlocks.BLACK_CONCRETE_WITH_BARS)
                        .build());
        farbas = Suppliers.memoize(() ->
                ImmutableBiMap.<Block, Item>builder()
                        .put(TechBlocks.LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.BLUE))
                        .put(TechBlocks.WHITE_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.WHITE))
                        .put(TechBlocks.ORANGE_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.ORANGE))
                        .put(TechBlocks.MAGENTA_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.MAGENTA))
                        .put(TechBlocks.LIGHT_BLUE_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.LIGHT_BLUE))
                        .put(TechBlocks.YELLOW_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.YELLOW))
                        .put(TechBlocks.LIME_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.LIME))
                        .put(TechBlocks.PINK_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.PINK))
                        .put(TechBlocks.GRAY_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.GRAY))
                        .put(TechBlocks.LIGHT_GRAY_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.LIGHT_GRAY))
                        .put(TechBlocks.CYAN_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.CYAN))
                        .put(TechBlocks.PURPLE_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.PURPLE))
                        .put(TechBlocks.BROWN_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.BROWN))
                        .put(TechBlocks.GREEN_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.GREEN))
                        .put(TechBlocks.RED_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.RED))
                        .put(TechBlocks.BLACK_LETTER_EXFOLIATED_CONCRETE, Items.DYE.pick(DyeColor.BLACK))
                        .build());
        decreases = Suppliers.memoize(() -> increases.get().inverse());
    }

    public static Optional<Block> getIncreasedExfoliationBlock(Block block) {
        return Optional.ofNullable(increases).map(map -> map.get().get(block));
    }

    public static Optional<Block> getDecreasedExfoliatedBlock(Block block) {
        return Optional.ofNullable(decreases.get().get(block));
    }

    public static Optional<Item> getCorrespondingDye(Block block) {
        return Optional.ofNullable(farbas.get().get(block));
    }

    public static Optional<BlockState> getDecreasedExfoliatedState(BlockState state) {
        return getDecreasedExfoliatedBlock(state.getBlock()).map(block -> block.withPropertiesOf(state));
    }

    public static Optional<BlockState> getIncreasedExfoliatedState(BlockState state) {
        return getIncreasedExfoliationBlock(state.getBlock()).map(block -> block.withPropertiesOf(state));
    }

    public static Block getUnaffectedExfoliatedBlock(Block block) {
        Block resultBlock = block;

        for (Block nextBlock = decreases.get().get(block);
             nextBlock != null;
             nextBlock = increases.get().get(nextBlock)
        ) {
            resultBlock = nextBlock;
        }

        return resultBlock;
    }

    public static BlockState getUnaffectedExfoliationState(BlockState state) {
        return getUnaffectedExfoliatedBlock(state.getBlock()).withPropertiesOf(state);
    }
}
