package com.ortodontalio.alphaesletters.tech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ConcreteWithBars extends RotatedPillarBlock {
    public ConcreteWithBars(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    protected void spawnAfterBreak(@NonNull BlockState state, @NonNull ServerLevel world,
                                   @NonNull BlockPos pos, @NonNull ItemStack tool,
                                   boolean dropExperience, @Nullable Entity entity) {
        super.spawnAfterBreak(state, world, pos, tool, dropExperience, entity);
        HolderLookup.Provider wrapperLookup = world.registryAccess();

        Holder<Enchantment> silkTouch = wrapperLookup
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        boolean hasSilkTouch = EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
        if (!hasSilkTouch) {
            BlockState bars = Blocks.IRON_BARS.defaultBlockState();
            world.setBlock(pos, bars, 3);
        }
    }
}
