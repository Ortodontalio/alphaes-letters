package com.ortodontalio.alphaesletters.common;

import com.mojang.serialization.Codec;
import com.ortodontalio.alphaesletters.util.ExfoliatableRegistry;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public interface Exfoliatable extends WeatheringCopper {

    @Override
    default @NonNull Optional<BlockState> getNext(BlockState state) {
        return ExfoliatableRegistry.getIncreasedExfoliationBlock(state.getBlock())
                .map(block -> {
                    BlockState nextState = block.getStateDefinition().any();
                    if (nextState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                            && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                        nextState = nextState.setValue(
                                BlockStateProperties.HORIZONTAL_FACING,
                                state.getValue(BlockStateProperties.HORIZONTAL_FACING));
                    }
                    return nextState;
                });
    }

    ExfoliatedLevel getDegradationLevel();

    @Override
    default float getChanceModifier() {
        return this.getDegradationLevel() == ExfoliatedLevel.UNAFFECTED ? 1.5F : 2;
    }

    enum ExfoliatedLevel implements StringRepresentable {
        UNAFFECTED("unaffected"),
        EXFOLIATED("exfoliated"),
        TURNED("turned");

        public static final Codec<ExfoliatedLevel> CODEC = StringRepresentable.fromValues(ExfoliatedLevel::values);
        private final String id;

        ExfoliatedLevel(final String id) {
            this.id = id;
        }

        @Override
        public @NonNull String getSerializedName() {
            return this.id;
        }
    }
}
