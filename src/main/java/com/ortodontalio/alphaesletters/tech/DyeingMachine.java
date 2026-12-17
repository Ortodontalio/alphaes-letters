package com.ortodontalio.alphaesletters.tech;

import com.mojang.serialization.MapCodec;
import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.entity.AlphaesBlockEntities;
import com.ortodontalio.alphaesletters.entity.DyeingMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;

public class DyeingMachine extends BaseEntityBlock implements EntityBlock {

    public static final IntegerProperty WATERED = IntegerProperty.create("watered", 0, 4);
    public static final MapCodec<DyeingMachine> CODEC = simpleCodec(sets -> new DyeingMachine());
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final String ID = "dyeing_machine";

    public DyeingMachine() {
        super(BlockBehaviour.Properties
                .of()
                .strength(4.0f, 6.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, ID))));
        this.registerDefaultState(this.defaultBlockState().setValue(WATERED, 0).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERED, FACING, LIT);
    }

    @Override
    protected @NonNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @NonNull RenderShape getRenderShape(@NonNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void affectNeighborsAfterRemoval(@NonNull BlockState state, ServerLevel world,
                                               @NonNull BlockPos pos, boolean moved) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof DyeingMachineBlockEntity dmEntity) {
            Containers.dropContents(world, pos, dmEntity);
            world.updateNeighbourForOutputSignal(pos, this);
        }
        super.affectNeighborsAfterRemoval(state, world, pos, moved);
    }

    @Override
    protected @NonNull InteractionResult useItemOn(@NonNull ItemStack itemInHand, @NonNull BlockState state,
                                                   Level world, @NonNull BlockPos pos, @NonNull Player player,
                                                   @NonNull InteractionHand hand, @NonNull BlockHitResult hit) {
        if (!world.isClientSide()) {
            DyeingMachineBlockEntity currentEntity = (DyeingMachineBlockEntity) world.getBlockEntity(pos);
            if (itemInHand.getItem().equals(Items.WATER_BUCKET) && currentEntity != null) {
                currentEntity.fillWater(world, pos);
                if (!player.isCreative()) {
                    player.setItemInHand(hand, Items.BUCKET.getDefaultInstance());
                }
                currentEntity.setChanged();
            } else if (itemInHand.getItem().equals(Items.BUCKET) && currentEntity != null &&
                    DyeingMachineBlockEntity.isFullyWatered(currentEntity)) {
                currentEntity.emptyWater(world, pos);
                player.setItemInHand(hand, Items.WATER_BUCKET.getDefaultInstance());
                currentEntity.setChanged();
            } else {
                MenuProvider screenHandlerFactory = state.getMenuProvider(world, pos);
                if (screenHandlerFactory != null) {
                    player.openMenu(screenHandlerFactory);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new DyeingMachineBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NonNull Level world, @NonNull BlockState state,
                                                                  @NonNull BlockEntityType<T> type) {
        return createTickerHelper(type, AlphaesBlockEntities.dyeingMachineEntity, DyeingMachineBlockEntity::tick);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public void animateTick(BlockState state, @NonNull Level world, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (state.getValue(LIT)) {
            double d = pos.getX() + 0.5;
            double e = pos.getY();
            double f = pos.getZ() + 0.5;
            if (Math.abs(random.nextDouble() - 10e-2) < 10e-2) {
                world.playLocalSound(d, e, f, SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS, SoundSource.BLOCKS, 0.4F, 0.5F, true);
            }
            Direction[] directions = Direction.values();
            for (Direction direction : directions) {
                d = 0.5625;
                Direction.Axis axis = direction.getAxis();
                e = axis == Direction.Axis.X ? 0.5 + d * direction.getStepX() : (double) random.nextFloat();
                f = axis == Direction.Axis.Y ? 0.5 + d * direction.getStepY() : (double) random.nextFloat();
                double g = axis == Direction.Axis.Z ? 0.5 + d * direction.getStepZ() : (double) random.nextFloat();
                world.addParticle(ParticleTypes.SMOKE, pos.getX() + e, pos.getY() + f, pos.getZ() + g,
                        0.0, 0.0, 0.0);
            }
        }
    }
}
