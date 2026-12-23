package com.ortodontalio.alphaesletters.common;

import com.mojang.serialization.MapCodec;
import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.entity.LetterBasicEntity;
import com.ortodontalio.alphaesletters.tags.AlphaesTags;
import com.ortodontalio.alphaesletters.tech.StrikethroughBlock;
import com.ortodontalio.alphaesletters.tech.TechBlockItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

import java.util.Map;

import static net.minecraft.tags.ItemTags.DYES;

public class LetterBasic extends BaseEntityBlock implements SimpleWaterloggedBlock, HasColor {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty HAS_COVER = BooleanProperty.create("has_cover");
    public final String name;
    private static final Map<Item, DyeColor> DYE_COLORS = Map.ofEntries(
            Map.entry(Items.DYE.pick(DyeColor.WHITE), DyeColor.WHITE),
            Map.entry(Items.DYE.pick(DyeColor.ORANGE), DyeColor.ORANGE),
            Map.entry(Items.DYE.pick(DyeColor.MAGENTA), DyeColor.MAGENTA),
            Map.entry(Items.DYE.pick(DyeColor.LIGHT_BLUE), DyeColor.LIGHT_BLUE),
            Map.entry(Items.DYE.pick(DyeColor.YELLOW), DyeColor.YELLOW),
            Map.entry(Items.DYE.pick(DyeColor.LIME), DyeColor.LIME),
            Map.entry(Items.DYE.pick(DyeColor.PINK), DyeColor.PINK),
            Map.entry(Items.DYE.pick(DyeColor.GRAY), DyeColor.GRAY),
            Map.entry(Items.DYE.pick(DyeColor.LIGHT_GRAY), DyeColor.LIGHT_GRAY),
            Map.entry(Items.DYE.pick(DyeColor.CYAN), DyeColor.CYAN),
            Map.entry(Items.DYE.pick(DyeColor.PURPLE), DyeColor.PURPLE),
            Map.entry(Items.DYE.pick(DyeColor.BLUE), DyeColor.BLUE),
            Map.entry(Items.DYE.pick(DyeColor.BROWN), DyeColor.BROWN),
            Map.entry(Items.DYE.pick(DyeColor.GREEN), DyeColor.GREEN),
            Map.entry(Items.DYE.pick(DyeColor.RED), DyeColor.RED),
            Map.entry(Items.DYE.pick(DyeColor.BLACK), DyeColor.BLACK)
    );

    public LetterBasic(String name) {
        super(Properties
                .of()
                .mapColor(MapColor.SNOW)
                .strength(4.0f, 10.0f)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(LIT) ? 10 : 0)
                .noOcclusion()
                .requiresCorrectToolForDrops()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, name))));
        this.registerDefaultState(this.defaultBlockState()
                .setValue(LIT, false)
                .setValue(WATERLOGGED, false)
                .setValue(COLOR, DyeColor.WHITE)
                .setValue(HAS_COVER, false));
        this.name = name;
    }

    public String getLetterName() {
        return name;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, WATERLOGGED, COLOR, HAS_COVER);
    }

    @Override
    public @NonNull VoxelShape getShape(BlockState state, @NonNull BlockGetter world, @NonNull BlockPos pos,
                                        @NonNull CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> Block.box(0, 0, 0, 16, 16, 2);
            case WEST -> Block.box(14, 0, 0, 16, 16, 16);
            case EAST -> Block.box(0, 0, 0, 2, 16, 16);
            default -> Block.box(0, 0, 14, 16, 16, 16);
        };
    }

    @Override
    protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader world, @NonNull BlockPos pos, BlockState state, boolean includeData) {
        ItemStack copied = new ItemStack(state.getBlock(), 64);
        copied.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY
                .with(COLOR, state.getValue(COLOR))
                .with(LIT, state.getValue(LIT)));
        return copied;
    }

    @Override
    protected @NonNull InteractionResult useItemOn(ItemStack inHand, @NonNull BlockState state, @NonNull Level world, @NonNull BlockPos pos,
                                                   @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hit) {
        if (inHand.is(Items.GLOWSTONE_DUST) && !state.getValue(LIT)) {
            world.playSound(player, pos, SoundEvents.GLOW_ITEM_FRAME_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.isCreative()) {
                inHand.shrink(1);
            }
            var newState = state.setValue(LIT, true);
            world.setBlock(pos, newState, 3);
            world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
            return InteractionResult.SUCCESS;
        }
        if (inHand.is(AlphaesTags.Items.AXES) && state.getValue(LIT)) {
            world.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.isCreative()) {
                inHand.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            var newState = state.setValue(LIT, false);
            world.setBlock(pos, newState, 3);
            world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
            return InteractionResult.SUCCESS;
        }
        if (inHand.is(AlphaesTags.Items.HOES) && state.getValue(HAS_COVER)) {
            world.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.isCreative()) {
                inHand.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            var newState = state.setValue(HAS_COVER, false);
            world.setBlock(pos, newState, 3);
            world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
            afterUseHoe(world, pos);
            return InteractionResult.SUCCESS;
        }
        if (inHand.is(DYES) && !state.getValue(COLOR).equals(getDyeColorFromItem(inHand.getItem()))) {
            world.playSound(player, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.setBlock(pos, state.setValue(COLOR, getDyeColorFromItem(inHand.getItem())), 3);
            if (!player.isCreative()) {
                inHand.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        if (inHand.is(TechBlockItems.STRIKETHROUGH_BLOCK) && !state.getValue(HAS_COVER)) {
            world.playSound(player, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1F, 1F);
            BlockItemStateProperties component = inHand.get(DataComponents.BLOCK_STATE);
            DyeColor coverColor = DyeColor.WHITE;
            if (component != null) {
                coverColor = component.get(StrikethroughBlock.COLOR);
            }
            LetterBasicEntity entity = (LetterBasicEntity) world.getBlockEntity(pos);
            if (entity != null) {
                entity.setCoverColor(coverColor);
                var newState = state.setValue(HAS_COVER, true);
                world.setBlock(pos, newState, 3);
                world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
                if (!player.isCreative()) {
                    inHand.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    private void afterUseHoe(Level world, BlockPos pos) {
        ItemEntity itemEntity = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                new ItemStack(Items.STICK, world.getRandom().nextIntBetweenInclusive(1, 8)));
        itemEntity.setDefaultPickUpDelay();
        world.addFreshEntity(itemEntity);
    }

    @Override
    public @NonNull BlockState playerWillDestroy(Level world, @NonNull BlockPos pos, @NonNull BlockState state,
                                                 @NonNull Player player) {
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof LetterBasicEntity) {
            world.removeBlockEntity(pos);
        }
        if (state.getValue(HAS_COVER)) {
            afterUseHoe(world, pos);
        }
        return super.playerWillDestroy(world, pos, state, player);
    }

    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new LetterBasicEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
        BlockItemStateProperties props = ctx.getItemInHand().getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        DyeColor color = props.get(COLOR);
        if (color != null) {
            state = state.setValue(COLOR, color);
        }
        return state;
    }

    @Override
    public @NonNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED)
                ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected @NonNull BlockState updateShape(BlockState state, @NonNull LevelReader world,
                                              @NonNull ScheduledTickAccess tickView,
                                              @NonNull BlockPos pos, @NonNull Direction direction,
                                              @NonNull BlockPos neighborPos,
                                              @NonNull BlockState neighborState, @NonNull RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            tickView.scheduleTick(pos, Fluids.WATER, 5);
        }
        return super.updateShape(state, world, tickView, pos, direction, neighborPos, neighborState, random);
    }

    public static DyeColor getDyeColorFromItem(Item item) {
        return DYE_COLORS.getOrDefault(item, DyeColor.WHITE);
    }

    @Override
    protected @NonNull MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(sets -> new LetterBasic(name));
    }
}
