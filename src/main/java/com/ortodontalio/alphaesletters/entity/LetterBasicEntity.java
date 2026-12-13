package com.ortodontalio.alphaesletters.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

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
        markDirty();
        if (world != null && !world.isClient()) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
        }
    }

    @Override
    protected void writeData(net.minecraft.storage.WriteView view) {
        super.writeData(view);
        view.putString("CoverColor", coverColor.asString());
    }

    @Override
    protected void readData(net.minecraft.storage.ReadView view) {
        super.readData(view);
        var colorOpt = view.getOptionalString("CoverColor");
        colorOpt.ifPresent(s -> coverColor = DyeColor.byId(s, DyeColor.WHITE));
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return createNbt(registries);
    }

    @Override
    public @Nullable Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
