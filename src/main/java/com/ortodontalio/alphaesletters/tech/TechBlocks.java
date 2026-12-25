package com.ortodontalio.alphaesletters.tech;

import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.common.Exfoliatable;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

import static com.ortodontalio.alphaesletters.tech.LetterFerroconcrete.LIT;

public class TechBlocks {

    public static final Block CONCRETE_WITH_BARS = registerConcreteWithBars("concrete_with_bars",
            MapColor.TERRACOTTA_WHITE);
    public static final Block ORANGE_CONCRETE_WITH_BARS = registerConcreteWithBars("orange_concrete_with_bars",
            MapColor.COLOR_ORANGE);
    public static final Block MAGENTA_CONCRETE_WITH_BARS = registerConcreteWithBars("magenta_concrete_with_bars",
            MapColor.COLOR_MAGENTA);
    public static final Block BLUE_CONCRETE_WITH_BARS = registerConcreteWithBars("blue_concrete_with_bars",
            MapColor.COLOR_BLUE);
    public static final Block LIGHT_BLUE_CONCRETE_WITH_BARS = registerConcreteWithBars("light_blue_concrete_with_bars",
            MapColor.COLOR_LIGHT_BLUE);
    public static final Block YELLOW_CONCRETE_WITH_BARS = registerConcreteWithBars("yellow_concrete_with_bars",
            MapColor.COLOR_YELLOW);
    public static final Block LIME_CONCRETE_WITH_BARS = registerConcreteWithBars("lime_concrete_with_bars",
            MapColor.COLOR_LIGHT_GREEN);
    public static final Block PINK_CONCRETE_WITH_BARS = registerConcreteWithBars("pink_concrete_with_bars",
            MapColor.COLOR_PINK);
    public static final Block GRAY_CONCRETE_WITH_BARS = registerConcreteWithBars("gray_concrete_with_bars",
            MapColor.COLOR_GRAY);
    public static final Block LIGHT_GRAY_CONCRETE_WITH_BARS = registerConcreteWithBars("light_gray_concrete_with_bars",
            MapColor.COLOR_LIGHT_GRAY);
    public static final Block CYAN_CONCRETE_WITH_BARS = registerConcreteWithBars("cyan_concrete_with_bars",
            MapColor.COLOR_CYAN);
    public static final Block PURPLE_CONCRETE_WITH_BARS = registerConcreteWithBars("purple_concrete_with_bars",
            MapColor.COLOR_PURPLE);
    public static final Block BROWN_CONCRETE_WITH_BARS = registerConcreteWithBars("brown_concrete_with_bars",
            MapColor.COLOR_BROWN);
    public static final Block GREEN_CONCRETE_WITH_BARS = registerConcreteWithBars("green_concrete_with_bars",
            MapColor.COLOR_GREEN);
    public static final Block RED_CONCRETE_WITH_BARS = registerConcreteWithBars("red_concrete_with_bars",
            MapColor.COLOR_RED);
    public static final Block BLACK_CONCRETE_WITH_BARS = registerConcreteWithBars("black_concrete_with_bars",
            MapColor.COLOR_BLACK);

    public static final Block LETTER_POWDER = registerLetterPowder("letter_powder",
            MapColor.TERRACOTTA_WHITE,
            CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.WHITE));
    public static final Block ORANGE_LETTER_POWDER = registerLetterPowder("orange_letter_powder",
            MapColor.TERRACOTTA_ORANGE,
            ORANGE_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.ORANGE));
    public static final Block MAGENTA_LETTER_POWDER = registerLetterPowder("magenta_letter_powder",
            MapColor.TERRACOTTA_MAGENTA,
            MAGENTA_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.MAGENTA));
    public static final Block BLUE_LETTER_POWDER = registerLetterPowder("blue_letter_powder",
            MapColor.TERRACOTTA_BLUE,
            BLUE_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.BLUE));
    public static final Block LIGHT_BLUE_LETTER_POWDER = registerLetterPowder("light_blue_letter_powder",
            MapColor.TERRACOTTA_LIGHT_BLUE,
            LIGHT_BLUE_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.LIGHT_BLUE));
    public static final Block YELLOW_LETTER_POWDER = registerLetterPowder("yellow_letter_powder",
            MapColor.TERRACOTTA_YELLOW,
            YELLOW_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.YELLOW));
    public static final Block LIME_LETTER_POWDER = registerLetterPowder("lime_letter_powder",
            MapColor.TERRACOTTA_LIGHT_GREEN,
            LIME_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.LIME));
    public static final Block PINK_LETTER_POWDER = registerLetterPowder("pink_letter_powder",
            MapColor.TERRACOTTA_PINK,
            PINK_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.PINK));
    public static final Block GRAY_LETTER_POWDER = registerLetterPowder("gray_letter_powder",
            MapColor.TERRACOTTA_GRAY,
            GRAY_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.GRAY));
    public static final Block LIGHT_GRAY_LETTER_POWDER = registerLetterPowder("light_gray_letter_powder",
            MapColor.TERRACOTTA_LIGHT_GRAY,
            LIGHT_GRAY_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.LIGHT_GRAY));
    public static final Block CYAN_LETTER_POWDER = registerLetterPowder("cyan_letter_powder",
            MapColor.TERRACOTTA_CYAN,
            CYAN_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.CYAN));
    public static final Block PURPLE_LETTER_POWDER = registerLetterPowder("purple_letter_powder",
            MapColor.TERRACOTTA_PURPLE,
            PURPLE_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.PURPLE));
    public static final Block BROWN_LETTER_POWDER = registerLetterPowder("brown_letter_powder",
            MapColor.TERRACOTTA_BROWN,
            BROWN_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.BROWN));
    public static final Block GREEN_LETTER_POWDER = registerLetterPowder("green_letter_powder",
            MapColor.TERRACOTTA_GREEN,
            GREEN_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.GREEN));
    public static final Block RED_LETTER_POWDER = registerLetterPowder("red_letter_powder",
            MapColor.TERRACOTTA_RED,
            RED_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.RED));
    public static final Block BLACK_LETTER_POWDER = registerLetterPowder("black_letter_powder",
            MapColor.TERRACOTTA_BLACK,
            BLACK_CONCRETE_WITH_BARS,
            Blocks.CONCRETE_POWDER.pick(DyeColor.BLACK));

    public static final Block LETTER_CONCRETE = getFullyPaintedFerroconcrete("letter_concrete", MapColor.COLOR_BLUE);
    public static final Block WHITE_LETTER_CONCRETE = getFullyPaintedFerroconcrete("white_letter_concrete",
            MapColor.SNOW);
    public static final Block ORANGE_LETTER_CONCRETE = getFullyPaintedFerroconcrete("orange_letter_concrete",
            MapColor.COLOR_ORANGE);
    public static final Block MAGENTA_LETTER_CONCRETE = getFullyPaintedFerroconcrete("magenta_letter_concrete",
            MapColor.COLOR_MAGENTA);
    public static final Block LIGHT_BLUE_LETTER_CONCRETE = getFullyPaintedFerroconcrete("light_blue_letter_concrete",
            MapColor.COLOR_LIGHT_BLUE);
    public static final Block YELLOW_LETTER_CONCRETE = getFullyPaintedFerroconcrete("yellow_letter_concrete",
            MapColor.COLOR_YELLOW);
    public static final Block LIME_LETTER_CONCRETE = getFullyPaintedFerroconcrete("lime_letter_concrete",
            MapColor.COLOR_LIGHT_GREEN);
    public static final Block PINK_LETTER_CONCRETE = getFullyPaintedFerroconcrete("pink_letter_concrete",
            MapColor.COLOR_PINK);
    public static final Block GRAY_LETTER_CONCRETE = getFullyPaintedFerroconcrete("gray_letter_concrete",
            MapColor.COLOR_GRAY);
    public static final Block LIGHT_GRAY_LETTER_CONCRETE = getFullyPaintedFerroconcrete("light_gray_letter_concrete",
            MapColor.COLOR_LIGHT_GRAY);
    public static final Block CYAN_LETTER_CONCRETE = getFullyPaintedFerroconcrete("cyan_letter_concrete",
            MapColor.COLOR_CYAN);
    public static final Block PURPLE_LETTER_CONCRETE = getFullyPaintedFerroconcrete("purple_letter_concrete",
            MapColor.COLOR_PURPLE);
    public static final Block BROWN_LETTER_CONCRETE = getFullyPaintedFerroconcrete("brown_letter_concrete",
            MapColor.COLOR_BROWN);
    public static final Block GREEN_LETTER_CONCRETE = getFullyPaintedFerroconcrete("green_letter_concrete",
            MapColor.COLOR_GREEN);
    public static final Block RED_LETTER_CONCRETE = getFullyPaintedFerroconcrete("red_letter_concrete",
            MapColor.COLOR_RED);
    public static final Block BLACK_LETTER_CONCRETE = getFullyPaintedFerroconcrete("black_letter_concrete",
            MapColor.COLOR_BLACK);

    public static final Block LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete("letter_exfoliated_concrete",
            MapColor.COLOR_BLUE);
    public static final Block WHITE_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "white_letter_exfoliated_concrete", MapColor.SNOW);
    public static final Block ORANGE_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "orange_letter_exfoliated_concrete", MapColor.COLOR_ORANGE);
    public static final Block MAGENTA_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "magenta_letter_exfoliated_concrete", MapColor.COLOR_MAGENTA);
    public static final Block LIGHT_BLUE_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "light_blue_letter_exfoliated_concrete", MapColor.COLOR_LIGHT_BLUE);
    public static final Block YELLOW_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "yellow_letter_exfoliated_concrete", MapColor.COLOR_YELLOW);
    public static final Block LIME_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "lime_letter_exfoliated_concrete", MapColor.COLOR_LIGHT_GREEN);
    public static final Block PINK_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "pink_letter_exfoliated_concrete", MapColor.COLOR_PINK);
    public static final Block GRAY_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "gray_letter_exfoliated_concrete", MapColor.COLOR_GRAY);
    public static final Block LIGHT_GRAY_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "light_gray_letter_exfoliated_concrete", MapColor.COLOR_LIGHT_GRAY);
    public static final Block CYAN_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "cyan_letter_exfoliated_concrete", MapColor.COLOR_CYAN);
    public static final Block PURPLE_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "purple_letter_exfoliated_concrete", MapColor.COLOR_PURPLE);
    public static final Block BROWN_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "brown_letter_exfoliated_concrete", MapColor.COLOR_BROWN);
    public static final Block GREEN_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "green_letter_exfoliated_concrete", MapColor.COLOR_GREEN);
    public static final Block RED_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "red_letter_exfoliated_concrete", MapColor.COLOR_RED);
    public static final Block BLACK_LETTER_EXFOLIATED_CONCRETE = getExfoliatedFerroconcrete(
            "black_letter_exfoliated_concrete", MapColor.COLOR_BLACK);

    public static final Block DYEING_MACHINE = registerDyeingMachine();

    public static final Block STRIKETHROUGH_BLOCK = registerStrikethroughBlock();
    public static final Block IRON_FENCE = registerIronFenceBlock();
    public static final Block IRON_FENCE_GATE = registerIronFenceGate();

    //Temporal registration for migration
    @Deprecated
    public static final Block CROPPED_FERROCONCRETE = Registry.register(
            BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, CroppedFerroconcrete.ID), new CroppedFerroconcrete());

    private static Block getFullyPaintedFerroconcrete(String id, MapColor mapColor) {
        return registerFerroconcrete(id, Exfoliatable.ExfoliatedLevel.UNAFFECTED, mapColor);
    }

    private static Block getExfoliatedFerroconcrete(String id, MapColor mapColor) {
        return registerFerroconcrete(id, Exfoliatable.ExfoliatedLevel.EXFOLIATED, mapColor);
    }

    private static Block registerFerroconcrete(String id, Exfoliatable.ExfoliatedLevel level, MapColor mapColor) {
        return Blocks.register(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, id)),
                settings -> new LetterFerroconcrete(level, settings), BlockBehaviour.Properties
                        .of()
                        .mapColor(mapColor)
                        .strength(5.0f, 10.0f)
                        .sound(BlockSoundSets.STONE)
                        .lightLevel(state -> state.getValue(LIT) ? 10 : 0)
                        .randomTicks()
                        .requiresCorrectToolForDrops());
    }

    private static Block registerDyeingMachine() {
        return Registry.register(BuiltInRegistries.BLOCK, ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, DyeingMachine.ID)), new DyeingMachine());
    }

    private static Block registerConcreteWithBars(String id, MapColor mapColor) {
        return Blocks.register(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, id)),
                ConcreteWithBars::new, BlockBehaviour.Properties
                        .of()
                        .mapColor(mapColor)
                        .strength(7.0f, 8.0f)
                        .sound(BlockSoundSets.STONE)
                        .requiresCorrectToolForDrops());
    }

    private static Block registerLetterPowder(String id, MapColor mapColor, Block relatedConcrete,
                                              Block relatedVanillaPowder) {
        return Blocks.register(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, id)),
                settings -> new LetterPowder(settings, relatedConcrete, relatedVanillaPowder),
                BlockBehaviour.Properties
                        .of()
                        .mapColor(mapColor)
                        .strength(2.0f, 1.0f)
                        .sound(BlockSoundSets.SAND));
    }

    private static Block registerStrikethroughBlock() {
        return Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID,
                "strikethrough_block"), new StrikethroughBlock());
    }

    private static Block registerIronFenceBlock() {
        return Blocks.register(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID,
                        "iron_fence")),
                FenceBlock::new, BlockBehaviour.Properties.of()
                        .mapColor(MapColor.METAL)
                        .sound(BlockSoundSets.METAL)
                        .strength(5.0f, 6.0f)
                        .requiresCorrectToolForDrops());
    }

    private static Block registerIronFenceGate() {
        return Blocks.register(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID,
                        "iron_fence_gate")),
                settings -> new FenceGateBlock(WoodType.WARPED, settings), BlockBehaviour.Properties.of()
                        .mapColor(MapColor.METAL)
                        .strength(5.0f, 6.0f)
                        .sound(BlockSoundSets.METAL)
                        .requiresCorrectToolForDrops());
    }

    public static void registerAll() {
        // Empty, since all blocks have been registered in static way.
    }
}
