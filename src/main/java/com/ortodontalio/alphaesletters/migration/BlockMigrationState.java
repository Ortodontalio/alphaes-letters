package com.ortodontalio.alphaesletters.migration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;

public class BlockMigrationState extends PersistentState {
    private static final String NAME = "alphaesletters_migration";
    private int migrationVersion = 0;

    public static final Codec<BlockMigrationState> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("migrationVersion", 0).forGetter(BlockMigrationState::getMigrationVersion)
            ).apply(instance, version -> {
                BlockMigrationState state = new BlockMigrationState();
                state.migrationVersion = version;
                return state;
            })
    );

    public BlockMigrationState() {
    }

    public int getMigrationVersion() {
        return migrationVersion;
    }

    public void setMigrationVersion(int version) {
        this.migrationVersion = version;
        markDirty();
    }

    public static BlockMigrationState getOrCreate(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(getType());
    }

    public static PersistentStateType<BlockMigrationState> getType() {
        return new PersistentStateType<BlockMigrationState>(
                NAME,
                BlockMigrationState::new,
                CODEC,
                DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES
        );
    }
}

