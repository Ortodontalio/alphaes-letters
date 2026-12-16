package com.ortodontalio.alphaesletters.common;

import com.mojang.serialization.Codec;
import com.ortodontalio.alphaesletters.util.ExfoliatableRegistry;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public interface Exfoliatable extends WeatheringCopper {

    @Override
    default Optional<BlockState> getNext(BlockState state) {
        return ExfoliatableRegistry.getIncreasedExfoliationBlock(state.getBlock())
                .map(block -> {
                    BlockState nextState = block.getStateDefinition().any();
                    if (nextState.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                            && state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)) {
                        nextState = nextState.setValue(
                                net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,
                                state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING));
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

        private ExfoliatedLevel(final String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
}
