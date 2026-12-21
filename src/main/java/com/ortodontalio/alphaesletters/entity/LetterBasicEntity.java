package com.ortodontalio.alphaesletters.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class LetterBasicEntity extends BlockEntity {
    private DyeColor coverColor = DyeColor.WHITE;

    public LetterBasicEntity(BlockPos pos, BlockState state) {
        super(AlphaesBlockEntities.letterBasicBlockEntity, pos, state);
    }

    public DyeColor getCoverColor() {
        return coverColor;
    }

    public void setCoverColor(DyeColor color) {
        this.coverColor = color;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putString("CoverColor", coverColor.getSerializedName());
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        String colorName = input.getStringOr("CoverColor", "");
        if (!colorName.isEmpty()) {
            coverColor = DyeColor.byName(colorName, DyeColor.WHITE);
        }
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderLookup.@NonNull Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
