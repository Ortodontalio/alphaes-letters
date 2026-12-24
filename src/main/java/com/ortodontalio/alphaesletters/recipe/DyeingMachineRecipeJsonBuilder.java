package com.ortodontalio.alphaesletters.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DyeingMachineRecipeJsonBuilder implements RecipeBuilder {

    private static final String BLOCK_TAG_NULL_ERR = "Both the input block and the tag are null";
    private final HolderLookup<Item> registryLookup;
    private final Item output;
    private final Item inputDye;
    private Item inputBlock;
    private TagKey<Item> inputTag;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    public static DyeingMachineRecipeJsonBuilder create(HolderLookup<Item> registryLookup, Item output, Item inputDye, Item inputBlock) {
        return new DyeingMachineRecipeJsonBuilder(registryLookup, output, inputDye, inputBlock);
    }

    public static DyeingMachineRecipeJsonBuilder create(HolderLookup<Item> registryLookup, Item output, Item inputDye, TagKey<Item> inputTag) {
        return new DyeingMachineRecipeJsonBuilder(registryLookup, output, inputDye, inputTag);
    }

    private DyeingMachineRecipeJsonBuilder(HolderLookup<Item> registryLookup, Item output, Item inputDye, Item inputBlock) {
        this.registryLookup = registryLookup;
        this.output = output;
        this.inputDye = inputDye;
        this.inputBlock = inputBlock;
    }

    private DyeingMachineRecipeJsonBuilder(HolderLookup<Item> registryLookup, Item output, Item inputDye, TagKey<Item> inputTag) {
        this.registryLookup = registryLookup;
        this.output = output;
        this.inputDye = inputDye;
        this.inputTag = inputTag;
    }

    @Override
    public @NonNull DyeingMachineRecipeJsonBuilder unlockedBy(@NonNull String name, @NonNull Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    @Override
    public @NonNull DyeingMachineRecipeJsonBuilder group(String group) {
        return this;
    }

    public Item getResult() {
        return output;
    }

    @Override
    public @NonNull ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(new ItemStackTemplate(output));
    }

    @Override
    public void save(RecipeOutput exporter, ResourceKey<Recipe<?>> recipeId) {
        Advancement.Builder builder = exporter.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(exporter.lookup(Registries.RECIPE).getOrThrow(recipeId)))
                .rewards(AdvancementRewards.Builder.recipe(recipeId))
                .requirements(AdvancementRequirements.Strategy.OR);
        Objects.requireNonNull(builder);
        criteria.forEach(builder::addCriterion);
        List<Ingredient> ingredients = new ArrayList<>();
        ingredients.add(Ingredient.of(inputDye));
        if (inputBlock != null) {
            ingredients.addFirst(Ingredient.of(inputBlock));
        } else if (inputTag != null) {
            ingredients.addFirst(Ingredient.of(registryLookup.getOrThrow(inputTag)));
        } else {
            throw new IllegalArgumentException(BLOCK_TAG_NULL_ERR);
        }
        DyeingMachineRecipe dyeingMachineRecipe = new DyeingMachineRecipe(ingredients, new ItemStackTemplate(output));
        exporter.accept(recipeId, dyeingMachineRecipe, builder.build(recipeId.identifier()));
    }
}
