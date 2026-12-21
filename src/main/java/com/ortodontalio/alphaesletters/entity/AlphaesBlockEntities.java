package com.ortodontalio.alphaesletters.entity;

import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.tech.TechBlocks;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;

import static com.ortodontalio.alphaesletters.AlphaesLetters.MOD_ID;

public class AlphaesBlockEntities {
    public static BlockEntityType<DyeingMachineBlockEntity> dyeingMachineEntity;
    public static BlockEntityType<LetterBasicEntity> letterBasicBlockEntity;

    private AlphaesBlockEntities() {
    }

    public static void registerEntities() {
        dyeingMachineEntity = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "dyeing_machine")),
                FabricBlockEntityTypeBuilder.create(DyeingMachineBlockEntity::new, TechBlocks.DYEING_MACHINE)
                        .build());
        letterBasicBlockEntity = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "letter_block")),
                FabricBlockEntityTypeBuilder.create(LetterBasicEntity::new, AlphaesUtils.getAllLetterBlocks()
                                .toArray(new LetterBasic[0]))
                        .build());
    }
}
