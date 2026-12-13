package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.tech.DyeingMachine;
import com.ortodontalio.alphaesletters.tech.TechBlocks;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.enums.RailShape;
import net.minecraft.client.data.BlockStateModelGenerator;
import net.minecraft.client.data.BlockStateVariantMap;
import net.minecraft.client.data.ItemModelGenerator;
import net.minecraft.client.data.Model;
import net.minecraft.client.data.ModelIds;
import net.minecraft.client.data.Models;
import net.minecraft.client.data.MultipartBlockModelDefinitionCreator;
import net.minecraft.client.data.TextureKey;
import net.minecraft.client.data.TextureMap;
import net.minecraft.client.data.TexturedModel;
import net.minecraft.client.data.VariantsBlockModelDefinitionCreator;
import net.minecraft.client.render.model.json.ModelVariant;
import net.minecraft.client.render.model.json.ModelVariantOperator;
import net.minecraft.client.render.model.json.MultipartModelConditionBuilder;
import net.minecraft.client.render.model.json.WeightedVariant;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.AxisRotation;
import net.minecraft.util.math.Direction;

import java.util.Optional;

public class ModelGenerator extends FabricModelProvider {

    public ModelGenerator(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator stateGenerator) {
        generateFenceBlockState(stateGenerator, TechBlocks.IRON_FENCE);
        generateFenceGateBlockState(stateGenerator, TechBlocks.IRON_FENCE_GATE, false);
        generateDyeingMachineBlockstate(stateGenerator);
        generateLettersBlockstates(stateGenerator);

        AlphaesUtils.getAllLetterConcretesBlocks().forEach(stateGenerator::registerSimpleCubeAll);
        AlphaesUtils.getAllExfoliatedConcreteBlocks().forEach(stateGenerator::registerSimpleCubeAll);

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

    private void generateFenceBlockState(BlockStateModelGenerator stateGenerator, Block fence) {
        Identifier postModel = ModelIds.getBlockModelId(fence).withSuffixedPath("_post");
        Identifier sideModel = ModelIds.getBlockModelId(fence).withSuffixedPath("_side");
        WeightedVariant postVariant = new WeightedVariant(Pool.of(new ModelVariant(postModel)));

        MultipartBlockModelDefinitionCreator supplier = MultipartBlockModelDefinitionCreator.create(fence);
        supplier.with(postVariant);
        supplier.with(new MultipartModelConditionBuilder().put(Properties.NORTH, true),
                new WeightedVariant(Pool.of(new ModelVariant(sideModel))));
        supplier.with(new MultipartModelConditionBuilder().put(Properties.EAST, true),
                new WeightedVariant(Pool.of(new ModelVariant(sideModel).with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R90)))));
        supplier.with(new MultipartModelConditionBuilder().put(Properties.SOUTH, true),
                new WeightedVariant(Pool.of(new ModelVariant(sideModel).with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R180)))));
        supplier.with(new MultipartModelConditionBuilder().put(Properties.WEST, true),
                new WeightedVariant(Pool.of(new ModelVariant(sideModel).with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R270)))));
        stateGenerator.blockStateCollector.accept(supplier);
    }

    private void generateFenceGateBlockState(BlockStateModelGenerator stateGenerator, Block fenceGate, boolean wall) {
        Identifier modelId = ModelIds.getBlockModelId(fenceGate);
        Identifier openModelId = ModelIds.getBlockModelId(fenceGate).withSuffixedPath("_open");
        Identifier wallModelId = ModelIds.getBlockModelId(fenceGate).withSuffixedPath("_wall");
        Identifier wallOpenModelId = ModelIds.getBlockModelId(fenceGate).withSuffixedPath("_wall_open");

        Identifier baseModelId = wall ? wallModelId : modelId;
        WeightedVariant baseVariant = new WeightedVariant(Pool.of(new ModelVariant(baseModelId)));

        var openMap = BlockStateVariantMap.operations(Properties.OPEN)
                .register(false, BlockStateModelGenerator.NO_OP)
                .register(true, wall
                        ? ModelVariantOperator.MODEL.withValue(wallOpenModelId)
                        : ModelVariantOperator.MODEL.withValue(openModelId));

        var facingMap = BlockStateVariantMap.operations(Properties.HORIZONTAL_FACING)
                .register(Direction.NORTH, BlockStateModelGenerator.NO_OP)
                .register(Direction.SOUTH, BlockStateModelGenerator.ROTATE_Y_180)
                .register(Direction.WEST, BlockStateModelGenerator.ROTATE_Y_270)
                .register(Direction.EAST, BlockStateModelGenerator.ROTATE_Y_90);

        var inWallMap = BlockStateVariantMap.operations(FenceGateBlock.IN_WALL)
                .register(false, BlockStateModelGenerator.NO_OP)
                .register(true, wall
                        ? ModelVariantOperator.MODEL.withValue(modelId)
                        : ModelVariantOperator.MODEL.withValue(wallModelId));

        VariantsBlockModelDefinitionCreator creator = VariantsBlockModelDefinitionCreator
                .of(fenceGate, baseVariant)
                .coordinate(openMap)
                .coordinate(facingMap)
                .coordinate(inWallMap);
        stateGenerator.blockStateCollector.accept(creator);
    }

    private void generateLettersBlockstates(BlockStateModelGenerator stateGenerator) {
        AlphaesUtils.getAllLetterBlocks()
                .stream()
                .map(LetterBasic.class::cast)
                .forEach(letter -> generateMultipartLetter(stateGenerator, letter));
    }

    private void generateDyeingMachineBlockstate(BlockStateModelGenerator stateGenerator) {
        registerDyeingMachineTexture(stateGenerator, "_top_empty", null);
        registerDyeingMachineTexture(stateGenerator, "_top_water_half_down", "_watered_half_down");
        registerDyeingMachineTexture(stateGenerator, "_top_water_half", "_watered_half");
        registerDyeingMachineTexture(stateGenerator, "_top_water_half_up", "_watered_half_up");
        registerDyeingMachineTexture(stateGenerator, "_top_water", "_watered_full");

        var wateredMap = BlockStateVariantMap.operations(DyeingMachine.WATERED)
                        .register(0, ModelVariantOperator.MODEL.withValue(ModelIds.getBlockModelId(TechBlocks.DYEING_MACHINE)))
                        .register(1, ModelVariantOperator.MODEL.withValue(ModelIds.getBlockSubModelId(TechBlocks.DYEING_MACHINE, "_watered_half_down")))
                        .register(2, ModelVariantOperator.MODEL.withValue(ModelIds.getBlockSubModelId(TechBlocks.DYEING_MACHINE, "_watered_half")))
                        .register(3, ModelVariantOperator.MODEL.withValue(ModelIds.getBlockSubModelId(TechBlocks.DYEING_MACHINE, "_watered_half_up")))
                        .register(4, ModelVariantOperator.MODEL.withValue(ModelIds.getBlockSubModelId(TechBlocks.DYEING_MACHINE, "_watered_full")));

        BlockStateVariantMap<ModelVariantOperator> rotationMap =
                BlockStateVariantMap.operations(Properties.HORIZONTAL_FACING)
                        .register(Direction.NORTH, BlockStateModelGenerator.NO_OP)
                        .register(Direction.SOUTH, BlockStateModelGenerator.ROTATE_Y_180)
                        .register(Direction.WEST, BlockStateModelGenerator.ROTATE_Y_270)
                        .register(Direction.EAST, BlockStateModelGenerator.ROTATE_Y_90);

        WeightedVariant dyeingMachineBase = new WeightedVariant(Pool.of(new ModelVariant(ModelIds.getBlockModelId(TechBlocks.DYEING_MACHINE))));
        VariantsBlockModelDefinitionCreator creator = VariantsBlockModelDefinitionCreator
                .of(TechBlocks.DYEING_MACHINE, dyeingMachineBase)
                .coordinate(wateredMap)
                .coordinate(rotationMap);
        stateGenerator.blockStateCollector.accept(creator);
    }

    private void registerDyeingMachineTexture(BlockStateModelGenerator stateGenerator, String frontTextureSuffix,
                                              String suffix) {
        Identifier top = TextureMap.getSubId(TechBlocks.DYEING_MACHINE, "_up");
        Identifier side = TextureMap.getSubId(TechBlocks.DYEING_MACHINE, "_top");
        Identifier bottom = TextureMap.getSubId(TechBlocks.DYEING_MACHINE, "_bottom");
        Identifier front = TextureMap.getSubId(TechBlocks.DYEING_MACHINE, frontTextureSuffix);
        Identifier particle = TextureMap.getId(Blocks.IRON_BLOCK);
        var texturedModel = TexturedModel.makeFactory(this::sideFrontTopBottomWithParticle, orientableBlock())
                .get(TechBlocks.DYEING_MACHINE)
                .textures(textures -> textures
                        .put(TextureKey.FRONT, front)
                        .put(TextureKey.TOP, top)
                        .put(TextureKey.SIDE, side)
                        .put(TextureKey.BOTTOM, bottom)
                        .put(TextureKey.PARTICLE, particle));
        if (suffix != null && !suffix.isEmpty()) {
            texturedModel.upload(TechBlocks.DYEING_MACHINE, suffix, stateGenerator.modelCollector);
        } else {
            texturedModel.upload(TechBlocks.DYEING_MACHINE, stateGenerator.modelCollector);
        }
    }

    private void registerLetterConcreteTexture(BlockStateModelGenerator stateGenerator,
                                               Block letterPowder,
                                               Block relatedPowder) {
        Identifier top = TextureMap.getId(relatedPowder);
        Identifier end = TextureMap.getSubId(letterPowder, "_up");
        var texturedModel = TexturedModel.makeFactory(block -> new TextureMap()
                .put(TextureKey.END, end)
                .put(TextureKey.SIDE, top), Models.CUBE_COLUMN);
        Identifier basicId = texturedModel.upload(letterPowder, stateGenerator.modelCollector);

        var texturedModelH = TexturedModel.makeFactory(block -> new TextureMap()
                .put(TextureKey.END, end)
                .put(TextureKey.SIDE, top), Models.CUBE_COLUMN_HORIZONTAL);
        Identifier horizId = texturedModelH.upload(letterPowder, stateGenerator.modelCollector);

        var axisMap = BlockStateVariantMap.operations(Properties.AXIS)
                .register(net.minecraft.util.math.Direction.Axis.Y, ModelVariantOperator.MODEL.withValue(basicId))
                .register(net.minecraft.util.math.Direction.Axis.Z, ModelVariantOperator.MODEL.withValue(horizId).then(BlockStateModelGenerator.ROTATE_X_90))
                .register(net.minecraft.util.math.Direction.Axis.X, ModelVariantOperator.MODEL.withValue(horizId).then(BlockStateModelGenerator.ROTATE_X_90).then(BlockStateModelGenerator.ROTATE_Y_90));

        WeightedVariant concreteBase = new WeightedVariant(Pool.of(new ModelVariant(basicId)));
        VariantsBlockModelDefinitionCreator creator = VariantsBlockModelDefinitionCreator
                .of(letterPowder, concreteBase)
                .coordinate(axisMap);
        stateGenerator.blockStateCollector.accept(creator);
    }

    private Model orientableBlock() {
        return new Model(Optional.of(Identifier.ofVanilla("block/orientable")), Optional.empty(),
                TextureKey.PARTICLE, TextureKey.TOP, TextureKey.BOTTOM, TextureKey.SIDE, TextureKey.FRONT);
    }

    private TextureMap sideFrontTopBottomWithParticle(Block block) {
        return new TextureMap()
                .put(TextureKey.PARTICLE, TextureMap.getId(block))
                .put(TextureKey.SIDE, TextureMap.getSubId(block, "_side"))
                .put(TextureKey.FRONT, TextureMap.getSubId(block, "_front"))
                .put(TextureKey.TOP, TextureMap.getSubId(block, "_top"))
                .put(TextureKey.BOTTOM, TextureMap.getSubId(block, "_bottom"));
    }

    private void generateMultipartLetter(BlockStateModelGenerator stateGenerator, LetterBasic letter) {
        Identifier letterModel = Identifier.of(
                AlphaesLetters.MOD_ID,
                "block/" + letter.getLetterName()
        );
        Identifier frameModel = Identifier.of(
                AlphaesLetters.MOD_ID,
                "block/strikethrough_block"
        );

        WeightedVariant letterVariant = new WeightedVariant(Pool.of(new ModelVariant(letterModel)));
        WeightedVariant frameVariant = new WeightedVariant(Pool.of(new ModelVariant(frameModel)));

        MultipartBlockModelDefinitionCreator supplier = MultipartBlockModelDefinitionCreator.create(letter);

        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.NORTH), letterVariant);
        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.SOUTH),
                new WeightedVariant(letterVariant.variants().transform(v -> v.with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R180)))));
        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.EAST),
                new WeightedVariant(letterVariant.variants().transform(v -> v.with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R90)))));
        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.WEST),
                new WeightedVariant(letterVariant.variants().transform(v -> v.with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R270)))));

        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.NORTH).put(LetterBasic.HAS_COVER, true), frameVariant);
        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.SOUTH).put(LetterBasic.HAS_COVER, true),
                new WeightedVariant(frameVariant.variants().transform(v -> v.with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R180)))));
        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.EAST).put(LetterBasic.HAS_COVER, true),
                new WeightedVariant(frameVariant.variants().transform(v -> v.with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R90)))));
        supplier.with(new MultipartModelConditionBuilder().put(LetterBasic.FACING, Direction.WEST).put(LetterBasic.HAS_COVER, true),
                new WeightedVariant(frameVariant.variants().transform(v -> v.with(ModelVariantOperator.ROTATION_Y.withValue(AxisRotation.R270)))));

        stateGenerator.blockStateCollector.accept(supplier);
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
    }
}
