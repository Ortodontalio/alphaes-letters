package com.ortodontalio.alphaesletters.tech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class LetterPowder extends RotatedPillarBlock {
    private final BlockState hardenedState, relatedVanillaPowder;

    public LetterPowder(BlockBehaviour.Properties settings, Block relatedConcrete, Block relatedVanillaPowder) {
        super(settings);
        this.hardenedState = relatedConcrete.defaultBlockState();
        this.relatedVanillaPowder = relatedVanillaPowder.defaultBlockState();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockGetter blockView = ctx.getLevel();
        BlockPos blockPos = ctx.getClickedPos();
        BlockState blockState = blockView.getBlockState(blockPos);
        return shouldHarden(blockView, blockPos, blockState)
                ? hardenedState
                : super.getStateForPlacement(ctx);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess tickView,
                                                   BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        return hardensOnAnySide(world, pos) ? this.hardenedState : super.updateShape(state, world,
                tickView, pos, direction, neighborPos, neighborState, random);
    }

    private static boolean hardensOnAnySide(BlockGetter world, BlockPos pos) {
        boolean bl = false;
        BlockPos.MutableBlockPos mutable = pos.mutable();
        Direction[] var4 = Direction.values();
        for (Direction direction : var4) {
            BlockState blockState = world.getBlockState(mutable);
            if (direction != Direction.DOWN || hardensIn(blockState)) {
                mutable.set(pos.relative(direction));
                blockState = world.getBlockState(mutable);
                if (hardensIn(blockState) && !blockState.isFaceSturdy(world, pos, direction.getOpposite())) {
                    bl = true;
                    break;
                }
            }
        }
        return bl;
    }

    private static boolean shouldHarden(BlockGetter world, BlockPos pos, BlockState state) {
        return hardensIn(state) || hardensOnAnySide(world, pos);
    }

    private static boolean hardensIn(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER);
    }

    @Override
    public void playerDestroy(Level world, Player player,
                           BlockPos pos, BlockState state,
                           BlockEntity blockEntity,
                           ItemStack stack) {
        ItemStack simplePowder = new ItemStack(relatedVanillaPowder.getBlock());
        player.awardStat(Stats.BLOCK_MINED.get(this));
        player.causeFoodExhaustion(0.005F);
        dropResources(relatedVanillaPowder, world, pos, blockEntity, player, simplePowder);
        BlockState bars = Blocks.IRON_BARS.defaultBlockState();
        world.setBlock(pos, bars, 3);
    }
}
