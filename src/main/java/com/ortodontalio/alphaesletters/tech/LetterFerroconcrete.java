package com.ortodontalio.alphaesletters.tech;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ortodontalio.alphaesletters.common.Exfoliatable;
import com.ortodontalio.alphaesletters.tags.AlphaesTags;
import com.ortodontalio.alphaesletters.util.ExfoliatableRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;

import static com.ortodontalio.alphaesletters.AlphaesGameRules.EXFOLIATION_GR;

public class LetterFerroconcrete extends Block implements Exfoliatable {
    public static final MapCodec<LetterFerroconcrete> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                            Exfoliatable.ExfoliatedLevel.CODEC.fieldOf("exfoliation_state")
                                    .forGetter(LetterFerroconcrete::getDegradationLevel))
                    .apply(instance, exfoliatedLevel -> new LetterFerroconcrete(exfoliatedLevel, BlockBehaviour.Properties.of()))
    );
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final Exfoliatable.ExfoliatedLevel exfoliatedLevel;

    public LetterFerroconcrete(Exfoliatable.ExfoliatedLevel exfoliatedLevel, BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(LIT, false));
        this.exfoliatedLevel = exfoliatedLevel;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public @NonNull MapCodec<LetterFerroconcrete> codec() {
        return CODEC;
    }

    @Override
    protected @NonNull InteractionResult useItemOn(ItemStack inHand, @NonNull BlockState state, @NonNull Level world,
                                                   @NonNull BlockPos pos, @NonNull Player player,
                                                   @NonNull InteractionHand hand, @NonNull BlockHitResult hit) {
        if (inHand.is(Items.GLOWSTONE_DUST) && !state.getValue(LIT)) {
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
                inHand.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            var newState = state.setValue(LIT, false);
            world.setBlock(pos, newState, 3);
            world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
            return InteractionResult.SUCCESS;
        }
        if (inHand.is(AlphaesTags.Items.FARBA_ITEMS) && exfoliatedLevel == ExfoliatedLevel.EXFOLIATED) {
            var correspondingDye = ExfoliatableRegistry.getCorrespondingDye(state.getBlock());
            if (correspondingDye.isEmpty() || !inHand.is(correspondingDye.get())) {
                return InteractionResult.PASS;
            }
            world.playSound(player, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.isCreative()) {
                inHand.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            world.levelEvent(player, LevelEvent.PARTICLES_SCRAPE, pos, 0);
            ExfoliatableRegistry.getDecreasedExfoliatedState(state)
                    .ifPresent(decreasedState -> {
                        world.setBlock(pos, decreasedState, Block.UPDATE_ALL);
                        world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, decreasedState));
                    });
            return InteractionResult.SUCCESS;
        }
        if (inHand.is(Items.BRUSH)) {
            world.playSound(player, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.isCreative()) {
                inHand.hurtAndBreak(10, player, hand == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            world.levelEvent(player, LevelEvent.PARTICLES_SCRAPE, pos, 0);
            ExfoliatableRegistry.getIncreasedExfoliatedState(state)
                    .ifPresent(increasedState -> {
                        world.setBlock(pos, increasedState, Block.UPDATE_ALL);
                        world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, increasedState));
                    });
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void randomTick(@NonNull BlockState state, ServerLevel world, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (world.getGameRules().get(EXFOLIATION_GR)) {
            this.changeOverTime(state, world, pos, random);
        }
    }

    @Override
    protected boolean isRandomlyTicking(@NonNull BlockState state) {
        return true;
    }

    public Exfoliatable.ExfoliatedLevel getDegradationLevel() {
        return this.exfoliatedLevel;
    }

    @Override
    public WeatheringCopper.@NonNull WeatherState getAge() {
        return switch (this.exfoliatedLevel) {
            case UNAFFECTED -> WeatheringCopper.WeatherState.UNAFFECTED;
            case EXFOLIATED -> WeatheringCopper.WeatherState.EXPOSED;
            case TURNED -> WeatheringCopper.WeatherState.WEATHERED;
        };
    }

    @Override
    protected void spawnAfterBreak(@NonNull BlockState state, @NonNull ServerLevel world,
                                   @NonNull BlockPos pos, @NonNull ItemStack tool,
                                   boolean dropExperience) {
        super.spawnAfterBreak(state, world, pos, tool, dropExperience);
        HolderLookup.Provider lookup = world.registryAccess();

        Holder<Enchantment> silkTouch = lookup
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        boolean hasSilkTouch = EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
        if (!hasSilkTouch) {
            BlockState bars = Blocks.IRON_BARS.defaultBlockState();
            world.setBlock(pos, bars, 3);
        }
    }
}
