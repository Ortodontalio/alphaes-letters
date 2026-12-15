package com.ortodontalio.alphaesletters.migration;

import com.mojang.serialization.Codec;
import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.common.LetterSpec;
import com.ortodontalio.alphaesletters.entity.LetterBasicEntity;
import com.ortodontalio.alphaesletters.letters.MiscLetters;
import com.ortodontalio.alphaesletters.tech.CroppedFerroconcrete;
import com.ortodontalio.alphaesletters.tech.LetterFerroconcrete;
import com.ortodontalio.alphaesletters.tech.StrikethroughBlock;
import com.ortodontalio.alphaesletters.tech.TechBlocks;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

import static net.minecraft.world.level.block.Block.UPDATE_ALL;

public final class BlockMigrationHandler {

    private static final int CURRENT_MIGRATION_VERSION = 1;
    private static final Identifier OLD_BLOCK_ID = Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "cropped_letter_concrete");
    private static final Identifier NEW_BLOCK_ID = Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "letter_concrete");
    private static final Map<ServerLevel, Queue<ChunkPos>> worldToProcessQueue = new HashMap<>();
    public static final AttachmentType<Boolean> MIGRATED_ATTACHMENT =
            AttachmentRegistry.createPersistent(
                    Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "chunk_migrated"),
                    Codec.BOOL
            );
    private static final int MAX_BLOCKS_PER_TICK = 50;
    private static final int CHUNK_SIZE = 16;

    private BlockMigrationHandler() {
    }

    public static void register() {
        // 1. NBT migration via mixin вЂ“ change ID in the palette
        // 2. Chunks processing in the queue
        ServerChunkEvents.CHUNK_LOAD.register((world, chunk, isNew) -> {
            if (world.isClientSide()) return;
            queueChunkForProcessing(world, chunk.getPos());
        });

        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getAllLevels().forEach(BlockMigrationHandler::processQueuedChunks)
        );

        // 3. Migration Version
        ServerLifecycleEvents.SERVER_STARTED.register(server ->
                server.getAllLevels().forEach(world -> {
                    if (world.isClientSide()) return;
                    BlockMigrationState state = BlockMigrationState.getOrCreate(world);
                    if (state.getMigrationVersion() < CURRENT_MIGRATION_VERSION) {
                        AlphaesLetters.LOGGER.info(String.format("World %s migration version updated",
                                world.dimension().identifier()));
                        state.setMigrationVersion(CURRENT_MIGRATION_VERSION);
                        state.setDirty();
                    }
                }));
    }

    private static boolean isChunkMigrated(ChunkAccess ChunkAccess) {
        return ChunkAccess.getAttachedOrElse(MIGRATED_ATTACHMENT, false);
    }

    private static void markChunkMigrated(ChunkAccess ChunkAccess) {
        ChunkAccess.setAttached(MIGRATED_ATTACHMENT, true);
    }

    /**
     * Palette NBT migration вЂ“ change old ID to new.
     */
    @SuppressWarnings("unused")
    public static void migrateChunkNbt(CompoundTag chunkNbt) {
        if (chunkNbt == null || !chunkNbt.contains("sections")) {
            return;
        }

        ListTag sections = chunkNbt.getListOrEmpty("sections");
        boolean modified = false;

        for (int i = 0; i < sections.size(); i++) {
            CompoundTag section = sections.getCompoundOrEmpty(i);
            CompoundTag blockStates = section.getCompoundOrEmpty("block_states");
            if (blockStates == null || blockStates.isEmpty()) continue;

            ListTag palette = blockStates.getListOrEmpty("palette");
            boolean paletteModified = false;

            for (int j = 0; j < palette.size(); j++) {
                CompoundTag entry = palette.getCompoundOrEmpty(j);
                if (entry.contains("Name")) {
                    String name = entry.getStringOr("Name", "");
                    if (OLD_BLOCK_ID.toString().equals(name)) {
                        entry.putString("Name", NEW_BLOCK_ID.toString());
                        paletteModified = true;
                    }
                }
            }

            if (paletteModified) {
                blockStates.put("palette", palette);
                section.put("block_states", blockStates);
                modified = true;
            }
        }

        if (modified) {
            chunkNbt.put("sections", sections);
            AlphaesLetters.LOGGER.info("Migrated NBT palette for ChunkAccess");
        }
    }

    private static void queueChunkForProcessing(ServerLevel world, ChunkPos chunkPos) {
        worldToProcessQueue.computeIfAbsent(world, k -> new ArrayDeque<>()).offer(chunkPos);
    }

    /**
     * OLD: Check, if the ChunkAccess contains letter_concrete with no-null property LETTER.
     */
    private static boolean shouldProcessChunk(ChunkAccess ChunkAccess) {
        if (ChunkAccess == null) return false;
        if (isChunkMigrated(ChunkAccess)) return false;
        Block oldBlock = BuiltInRegistries.BLOCK.get(OLD_BLOCK_ID).orElseThrow().value();
        for (LevelChunkSection section : ChunkAccess.getSections()) {
            if (section != null && section.maybeHas(state -> state.getBlock().equals(oldBlock))) {
                return true;
            }
        }
        return false;
    }

    private static void processQueuedChunks(ServerLevel world) {
        Queue<ChunkPos> queue = worldToProcessQueue.get(world);
        if (queue == null || queue.isEmpty()) return;

        int blocksProcessed = 0;
        while (!queue.isEmpty() && blocksProcessed < MAX_BLOCKS_PER_TICK) {
            ChunkPos chunkPos = queue.poll();
            LevelChunk ChunkAccess = world.getChunk(chunkPos.x(), chunkPos.z());
            if (shouldProcessChunk(ChunkAccess)) {
                blocksProcessed += migrateChunk(world, chunkPos);
                markChunkMigrated(ChunkAccess);
            }
        }
    }

    private static int migrateChunk(ServerLevel world, ChunkPos chunkPos) {
        AtomicInteger migrated = new AtomicInteger(0);
        int startX = chunkPos.getMinBlockX();
        int startZ = chunkPos.getMinBlockZ();
        Block sourceBlock = TechBlocks.CROPPED_FERROCONCRETE;

        for (int x = 0; x < CHUNK_SIZE; x++) {
            for (int z = 0; z < CHUNK_SIZE; z++) {
                int blockX = startX + x;
                int blockZ = startZ + z;
                int topY = world.getHeight(Heightmap.Types.MOTION_BLOCKING, blockX, blockZ);

                for (int y = world.getMinY(); y <= topY; y++) {
                    BlockPos pos = new BlockPos(blockX, y, blockZ);
                    BlockState state = world.getBlockState(pos);

                    if (!state.getBlock().equals(sourceBlock)) continue;

                    String letterName = state.getValue(CroppedFerroconcrete.LETTER);
                    if (letterName == null) continue;

                    Direction facing = state.getValue(CroppedFerroconcrete.FACING);
                    if (facing == null) continue;

                    boolean lit = state.getValue(CroppedFerroconcrete.LIT);
                    LetterSpec spec = AlphaesUtils.findLetterByName(letterName);
                    if (spec == MiscLetters.NONE) {
                        migrateCroppedBlockAndFinish(world, pos, lit, migrated);
                        continue;
                    }

                    Block replacementBlock = spec.getBlock();
                    DyeColor color = Optional.ofNullable(state.getValue(CroppedFerroconcrete.COLOR))
                            .orElse(DyeColor.WHITE);

                    processOldBlock(world, replacementBlock, facing, pos, color, lit, migrated);
                }
            }
        }
        return migrated.get();
    }

    @SuppressWarnings("java:S3252")
    private static void processOldBlock(ServerLevel world, Block replacementLetterBlock,
                                        Direction direction, BlockPos pos, DyeColor color,
                                        boolean lit, AtomicInteger migrated) {
        BlockState newState = replacementLetterBlock.defaultBlockState()
                .setValue(LetterBasic.FACING, direction)
                .setValue(LetterBasic.LIT, lit)
                .setValue(LetterBasic.COLOR, color);

        // Strikethrough block on +1 (if exists)
        BlockState strikeState = world.getBlockState(pos.offset(direction.getUnitVec3i()));
        DyeColor strikeColor = DyeColor.RED;
        if (strikeState.is(TechBlocks.STRIKETHROUGH_BLOCK)) {
            strikeColor = Optional.ofNullable(strikeState.getValue(StrikethroughBlock.COLOR))
                    .orElse(DyeColor.RED);
            newState = newState.setValue(LetterBasic.HAS_COVER, true);
        }

        // Letter set to +1
        BlockPos letterPos = pos.offset(direction.getUnitVec3i());
        world.setBlock(letterPos, newState, UPDATE_ALL);
        var blockEntity = world.getBlockEntity(letterPos);
        if (blockEntity instanceof LetterBasicEntity letterEntity) {
            letterEntity.setCoverColor(strikeColor);
        }

        migrateCroppedBlockAndFinish(world, pos, lit, migrated);
    }

    private static void migrateCroppedBlockAndFinish(ServerLevel world, BlockPos pos, boolean lit,
                                                     AtomicInteger migrated) {
        world.setBlock(pos, TechBlocks.LETTER_CONCRETE.defaultBlockState()
                .setValue(LetterFerroconcrete.LIT, lit), UPDATE_ALL);
        migrated.getAndIncrement();
    }
}
