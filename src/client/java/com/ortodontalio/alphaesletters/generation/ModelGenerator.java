package com.ortodontalio.alphaesletters.generation;

import com.mojang.math.Quadrant;
import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.tech.DyeingMachine;
import com.ortodontalio.alphaesletters.tech.TechBlocks;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class ModelGenerator extends FabricModelProvider {

    public ModelGenerator(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(@NonNull BlockModelGenerators stateGenerator) {
        generateFenceBlockState(stateGenerator, TechBlocks.IRON_FENCE);
        generateFenceGateBlockState(stateGenerator, TechBlocks.IRON_FENCE_GATE, false);
        generateDyeingMachineBlockstate(stateGenerator);
        generateLettersBlockstates(stateGenerator);

        AlphaesUtils.getAllLetterConcretesBlocks().forEach(block -> {
            MultiVariant variant = BlockModelGenerators.variant(new Variant(ModelLocationUtils.getModelLocation(block)));
            stateGenerator.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, variant));
            TexturedModel.CUBE.create(block, stateGenerator.modelOutput);
        });
        AlphaesUtils.getAllExfoliatedConcreteBlocks().forEach(block -> {
            MultiVariant variant = BlockModelGenerators.variant(new Variant(ModelLocationUtils.getModelLocation(block)));
            stateGenerator.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, variant));
            TexturedModel.CUBE.create(block, stateGenerator.modelOutput);
        });

        var concretes = AlphaesUtils.getAllConcreteBlocks();
        var barsConcretes = AlphaesUtils.getAllLetterConcretesWithBarsBlocks();
        for (int i = 0; i < concretes.size(); i++) {
            registerLetterConcreteTexture(stateGenerator, barsConcretes.get(i), concretes.get(i));
        }

        var concretePowders = AlphaesUtils.getAllConcretePowdersBlocks();
        var letterPowders = AlphaesUtils.getAllLetterPowdersBlocks();
        for (int i = 0; i < concretePowders.size(); i++) {
            registerLetterConcreteTexture(stateGenerator, letterPowders.get(i), concretePowders.get(i));
        }
    }

    private void generateFenceBlockState(BlockModelGenerators stateGenerator, Block fence) {
        Identifier postModel = ModelLocationUtils.getModelLocation(fence, "_post");
        Identifier sideModel = ModelLocationUtils.getModelLocation(fence, "_side");
        MultiVariant postVariant = BlockModelGenerators.variant(new Variant(postModel));

        MultiPartGenerator supplier = MultiPartGenerator.multiPart(fence);
        supplier.with(postVariant);
        supplier.with(new ConditionBuilder().term(BlockStateProperties.NORTH, true),
                BlockModelGenerators.variant(new Variant(sideModel)));
        supplier.with(new ConditionBuilder().term(BlockStateProperties.EAST, true),
                BlockModelGenerators.variant(new Variant(sideModel)).with(VariantMutator.Y_ROT.withValue(Quadrant.R90)));
        supplier.with(new ConditionBuilder().term(BlockStateProperties.SOUTH, true),
                BlockModelGenerators.variant(new Variant(sideModel)).with(VariantMutator.Y_ROT.withValue(Quadrant.R180)));
        supplier.with(new ConditionBuilder().term(BlockStateProperties.WEST, true),
                BlockModelGenerators.variant(new Variant(sideModel)).with(VariantMutator.Y_ROT.withValue(Quadrant.R270)));
        stateGenerator.blockStateOutput.accept(supplier);
    }

    private void generateFenceGateBlockState(BlockModelGenerators stateGenerator, Block fenceGate, boolean wall) {
        Identifier modelId = ModelLocationUtils.getModelLocation(fenceGate);
        Identifier openModelId = ModelLocationUtils.getModelLocation(fenceGate, "_open");
        Identifier wallModelId = ModelLocationUtils.getModelLocation(fenceGate, "_wall");
        Identifier wallOpenModelId = ModelLocationUtils.getModelLocation(fenceGate, "_wall_open");

        Identifier baseModelId = wall ? wallModelId : modelId;
        MultiVariant baseVariant = BlockModelGenerators.variant(new Variant(baseModelId));

        var openMap = PropertyDispatch.modify(BlockStateProperties.OPEN)
                .select(false, BlockModelGenerators.NOP)
                .select(true, wall
                        ? VariantMutator.MODEL.withValue(wallOpenModelId)
                        : VariantMutator.MODEL.withValue(openModelId));

        var facingMap = PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING)
                .select(Direction.NORTH, BlockModelGenerators.NOP)
                .select(Direction.SOUTH, BlockModelGenerators.Y_ROT_180)
                .select(Direction.WEST, BlockModelGenerators.Y_ROT_270)
                .select(Direction.EAST, BlockModelGenerators.Y_ROT_90);

        var inWallMap = PropertyDispatch.modify(FenceGateBlock.IN_WALL)
                .select(false, BlockModelGenerators.NOP)
                .select(true, wall
                        ? VariantMutator.MODEL.withValue(modelId)
                        : VariantMutator.MODEL.withValue(wallModelId));

        MultiVariantGenerator creator = MultiVariantGenerator.dispatch(fenceGate, baseVariant)
                .with(openMap)
                .with(facingMap)
                .with(inWallMap);
        stateGenerator.blockStateOutput.accept(creator);
    }

    private void generateLettersBlockstates(BlockModelGenerators stateGenerator) {
        AlphaesUtils.getAllLetterBlocks()
                .stream()
                .map(LetterBasic.class::cast)
                .forEach(letter -> generateMultipartLetter(stateGenerator, letter));
    }

    private void generateDyeingMachineBlockstate(BlockModelGenerators stateGenerator) {
        registerDyeingMachineTexture(stateGenerator, "_top_empty", null);
        registerDyeingMachineTexture(stateGenerator, "_top_water_half_down", "_watered_half_down");
        registerDyeingMachineTexture(stateGenerator, "_top_water_half", "_watered_half");
        registerDyeingMachineTexture(stateGenerator, "_top_water", "_watered_full");

        var wateredMap = PropertyDispatch.modify(DyeingMachine.WATERED)
                .select(0, BlockModelGenerators.NOP)
                .select(1, VariantMutator.MODEL.withValue(ModelLocationUtils.getModelLocation(TechBlocks.DYEING_MACHINE, "_watered_half_down")))
                .select(2, VariantMutator.MODEL.withValue(ModelLocationUtils.getModelLocation(TechBlocks.DYEING_MACHINE, "_watered_half")))
                .select(3, VariantMutator.MODEL.withValue(ModelLocationUtils.getModelLocation(TechBlocks.DYEING_MACHINE, "_watered_full")));

        PropertyDispatch<VariantMutator> rotationMap =
                PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING)
                        .select(Direction.NORTH, BlockModelGenerators.NOP)
                        .select(Direction.SOUTH, BlockModelGenerators.Y_ROT_180)
                        .select(Direction.WEST, BlockModelGenerators.Y_ROT_270)
                        .select(Direction.EAST, BlockModelGenerators.Y_ROT_90);

        MultiVariant dyeingMachineBase = BlockModelGenerators.variant(new Variant(ModelLocationUtils.getModelLocation(TechBlocks.DYEING_MACHINE)));
        MultiVariantGenerator creator = MultiVariantGenerator.dispatch(TechBlocks.DYEING_MACHINE, dyeingMachineBase)
                .with(wateredMap)
                .with(rotationMap);
        stateGenerator.blockStateOutput.accept(creator);
    }

    private void registerDyeingMachineTexture(BlockModelGenerators stateGenerator, String frontTextureSuffix,
                                              String suffix) {
        Material up = TextureMapping.getBlockTexture(TechBlocks.DYEING_MACHINE, "_up");
        Material down = TextureMapping.getBlockTexture(TechBlocks.DYEING_MACHINE, "_bottom");
        Material north = TextureMapping.getBlockTexture(TechBlocks.DYEING_MACHINE, frontTextureSuffix);
        Material south = TextureMapping.getBlockTexture(TechBlocks.DYEING_MACHINE, "_back");
        Material east = TextureMapping.getBlockTexture(TechBlocks.DYEING_MACHINE, "_east");
        Material west = TextureMapping.getBlockTexture(TechBlocks.DYEING_MACHINE, "_west");
        Material particle = TextureMapping.getBlockTexture(Blocks.IRON_BLOCK);
        var texturedModel = TexturedModel.createDefault(block -> new TextureMapping()
                                .put(TextureSlot.PARTICLE, particle)
                                .put(TextureSlot.UP, up)
                                .put(TextureSlot.DOWN, down)
                                .put(TextureSlot.NORTH, north)
                                .put(TextureSlot.SOUTH, south)
                                .put(TextureSlot.EAST, east)
                                .put(TextureSlot.WEST, west),
                        new ModelTemplate(Optional.of(Identifier.withDefaultNamespace("block/cube")), Optional.empty(),
                                TextureSlot.PARTICLE, TextureSlot.UP, TextureSlot.DOWN,
                                TextureSlot.NORTH, TextureSlot.SOUTH, TextureSlot.EAST, TextureSlot.WEST))
                .get(TechBlocks.DYEING_MACHINE)
                .updateTextures(textures -> textures
                        .put(TextureSlot.UP, up)
                        .put(TextureSlot.DOWN, down)
                        .put(TextureSlot.NORTH, north)
                        .put(TextureSlot.SOUTH, south)
                        .put(TextureSlot.EAST, east)
                        .put(TextureSlot.WEST, west)
                        .put(TextureSlot.PARTICLE, particle));
        if (suffix != null && !suffix.isEmpty()) {
            texturedModel.createWithSuffix(TechBlocks.DYEING_MACHINE, suffix, stateGenerator.modelOutput);
        } else {
            texturedModel.create(TechBlocks.DYEING_MACHINE, stateGenerator.modelOutput);
        }
    }

    private void registerLetterConcreteTexture(BlockModelGenerators stateGenerator,
                                               Block letterPowder,
                                               Block relatedPowder) {
        Material top = TextureMapping.getBlockTexture(relatedPowder);
        Material end = TextureMapping.getBlockTexture(letterPowder, "_up");
        var texturedModel = TexturedModel.createDefault(block -> new TextureMapping()
                        .put(TextureSlot.END, end)
                        .put(TextureSlot.SIDE, top), ModelTemplates.CUBE_COLUMN)
                .get(letterPowder);
        Identifier basicId = texturedModel.create(letterPowder, stateGenerator.modelOutput);

        var texturedModelH = TexturedModel.createDefault(block -> new TextureMapping()
                        .put(TextureSlot.END, end)
                        .put(TextureSlot.SIDE, top), ModelTemplates.CUBE_COLUMN_HORIZONTAL)
                .get(letterPowder);
        Identifier horizId = texturedModelH.create(letterPowder, stateGenerator.modelOutput);

        var axisMap = PropertyDispatch.modify(BlockStateProperties.AXIS)
                .select(Direction.Axis.Y, BlockModelGenerators.NOP)
                .select(Direction.Axis.Z, BlockModelGenerators.X_ROT_90)
                .select(Direction.Axis.X, BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_90));

        MultiVariant concreteBase = BlockModelGenerators.variant(new Variant(basicId));
        MultiVariantGenerator creator = MultiVariantGenerator.dispatch(letterPowder, concreteBase)
                .with(axisMap);
        stateGenerator.blockStateOutput.accept(creator);
    }

    private TextureMapping sideFrontTopBottomWithParticle(Block block) {
        return new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(block))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block, "_bottom"));
    }

    private void generateMultipartLetter(BlockModelGenerators stateGenerator, LetterBasic letter) {
        Identifier letterModel = Identifier.fromNamespaceAndPath(
                AlphaesLetters.MOD_ID,
                "block/" + letter.getLetterName()
        );
        Identifier frameModel = Identifier.fromNamespaceAndPath(
                AlphaesLetters.MOD_ID,
                "block/strikethrough_cover"
        );

        MultiVariant letterVariant = BlockModelGenerators.variant(new Variant(letterModel));
        MultiVariant frameVariant = BlockModelGenerators.variant(new Variant(frameModel));

        MultiPartGenerator supplier = MultiPartGenerator.multiPart(letter);

        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.NORTH), letterVariant);
        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.SOUTH),
                letterVariant.with(VariantMutator.Y_ROT.withValue(Quadrant.R180)));
        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.EAST),
                letterVariant.with(VariantMutator.Y_ROT.withValue(Quadrant.R90)));
        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.WEST),
                letterVariant.with(VariantMutator.Y_ROT.withValue(Quadrant.R270)));

        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.NORTH).term(LetterBasic.HAS_COVER, true), frameVariant);
        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.SOUTH).term(LetterBasic.HAS_COVER, true),
                frameVariant.with(VariantMutator.Y_ROT.withValue(Quadrant.R180)));
        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.EAST).term(LetterBasic.HAS_COVER, true),
                frameVariant.with(VariantMutator.Y_ROT.withValue(Quadrant.R90)));
        supplier.with(new ConditionBuilder().term(LetterBasic.FACING, Direction.WEST).term(LetterBasic.HAS_COVER, true),
                frameVariant.with(VariantMutator.Y_ROT.withValue(Quadrant.R270)));

        stateGenerator.blockStateOutput.accept(supplier);
    }

    @Override
    public void generateItemModels(@NonNull ItemModelGenerators itemModelGenerator) {
    }
}
