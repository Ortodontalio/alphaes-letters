package com.ortodontalio.alphaesletters.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ortodontalio.alphaesletters.entity.DyeingMachineBlockEntity;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Optional;

public class DyeingMachineRecipe implements Recipe<DyeingMachineBlockEntity.DyeingMachineRecipeInput> {
    private final ItemStackTemplate output;
    private final List<Ingredient> ingredients;

    public DyeingMachineRecipe(List<Ingredient> ingredients, ItemStackTemplate output) {
        this.output = output;
        this.ingredients = ingredients;
    }

    @Override
    public boolean matches(DyeingMachineBlockEntity.@NonNull DyeingMachineRecipeInput inventory, Level world) {
        if (world.isClientSide()) {
            return false;
        }
        return ingredients.get(0).test(inventory.getItem(1)) &&
                ingredients.get(1).test(inventory.getItem(2));
    }

    @Override
    public @NonNull ItemStack assemble(DyeingMachineBlockEntity.@NonNull DyeingMachineRecipeInput input) {
        return output.create();
    }

    public ItemStack getResult() {
        return output.create();
    }

    public ItemStackTemplate getOutputTemplate() {
        return output;
    }

    public @NonNull RecipeSerializer<DyeingMachineRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public @NonNull RecipeType<DyeingMachineRecipe> getType() {
        return Type.INSTANCE;
    }

    @Override
    public @NonNull PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(ingredients.stream().map(Optional::of).toList());
    }

    @Override
    public @NonNull String group() {
        return "";
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public @NonNull RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> allIngredients = NonNullList.create();
        allIngredients.addAll(ingredients);
        return allIngredients;
    }

    public static class Type implements RecipeType<DyeingMachineRecipe> {
        private Type() {
        }

        public static final Type INSTANCE = new Type();
        public static final String ID = "dyeing_machine";
    }

    private static final String INGREDIENTS_FIELD = "ingredients";
    private static final String OUTPUT_FIELD = "output";
    public static final MapCodec<DyeingMachineRecipe> RECIPE_CODEC = RecordCodecBuilder
            .mapCodec(in -> in.group(
                    Ingredient.CODEC.listOf(1, 9).fieldOf(INGREDIENTS_FIELD).forGetter(DyeingMachineRecipe::getIngredients),
                    ItemStackTemplate.CODEC.fieldOf(OUTPUT_FIELD).forGetter(DyeingMachineRecipe::getOutputTemplate)
            ).apply(in, DyeingMachineRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DyeingMachineRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodecWithRegistriesTrusted(Ingredient.CODEC.listOf(1, 9)),
            DyeingMachineRecipe::getIngredients,
            ItemStackTemplate.STREAM_CODEC,
            DyeingMachineRecipe::getOutputTemplate,
            DyeingMachineRecipe::new
    );

    public static final RecipeSerializer<DyeingMachineRecipe> SERIALIZER = new RecipeSerializer<>(RECIPE_CODEC, STREAM_CODEC);
}
