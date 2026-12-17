package com.ortodontalio.alphaesletters.migration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ortodontalio.alphaesletters.AlphaesLetters;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class BlockMigrationState extends SavedData {
    private static final Identifier NAME = Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "migration");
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
        setDirty();
    }

    public static BlockMigrationState getOrCreate(ServerLevel world) {
        return world.getDataStorage().computeIfAbsent(getType());
    }

    public static SavedDataType<BlockMigrationState> getType() {
        return new SavedDataType<>(
                NAME,
                BlockMigrationState::new,
                CODEC,
                DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES
        );
    }
}
