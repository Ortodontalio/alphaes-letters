package com.ortodontalio.alphaesletters.recipe;

import com.mojang.serialization.MapCodec;
import com.ortodontalio.alphaesletters.tech.DyeingMachine;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeSerializer;

import static com.ortodontalio.alphaesletters.AlphaesLetters.MOD_ID;

public class AlphaesRecipes {
    public static final RecipeSerializer<DyeStrikethroughBlockRecipe> FRAME_DYE_RECIPE =
            Registry.register(
                    BuiltInRegistries.RECIPE_SERIALIZER,
                    Identifier.fromNamespaceAndPath(MOD_ID, "dye_strikethrough_block"),
                    new RecipeSerializer<>(
                            MapCodec.unit(DyeStrikethroughBlockRecipe::new),
                            StreamCodec.unit(new DyeStrikethroughBlockRecipe())
                    )
            );
    public static final RecipeSerializer<CreateStrikethroughBlockRecipe> CREATE_FRAME_RECIPE =
            Registry.register(
                    BuiltInRegistries.RECIPE_SERIALIZER,
                    Identifier.fromNamespaceAndPath(MOD_ID, "create_strikethrough_block"),
                    new RecipeSerializer<>(
                            MapCodec.unit(CreateStrikethroughBlockRecipe::new),
                            StreamCodec.unit(new CreateStrikethroughBlockRecipe())
                    )
            );

    public static void registerRecipes() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ResourceKey.create(Registries.RECIPE_SERIALIZER,
                        Identifier.fromNamespaceAndPath(MOD_ID, DyeingMachine.ID)),
                DyeingMachineRecipe.SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_TYPE, ResourceKey.create(Registries.RECIPE_TYPE,
                        Identifier.fromNamespaceAndPath(MOD_ID, DyeingMachineRecipe.Type.ID)),
                DyeingMachineRecipe.Type.INSTANCE);
    }
}
