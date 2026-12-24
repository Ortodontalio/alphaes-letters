package com.ortodontalio.alphaesletters.generation;

import com.ortodontalio.alphaesletters.recipe.CreateStrikethroughBlockRecipe;
import com.ortodontalio.alphaesletters.recipe.DyeStrikethroughBlockRecipe;
import com.ortodontalio.alphaesletters.recipe.DyeingMachineRecipeJsonBuilder;
import com.ortodontalio.alphaesletters.tags.AlphaesTags;
import com.ortodontalio.alphaesletters.tech.TechBlockItems;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class CustomRecipeGenerator extends FabricRecipeProvider {

    public CustomRecipeGenerator(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    private void offerDyeingMachineRecipe(HolderLookup.Provider wrapperLookup, RecipeOutput recipeOutput, TagKey<Item> inputTag,
                                          Item inputDye, Item result) {
        DyeingMachineRecipeJsonBuilder.create(wrapperLookup.lookupOrThrow(Registries.ITEM), result, inputDye, inputTag)
                .save(recipeOutput, ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(result)));
    }

    private void offerDyeingMachineRecipe(HolderLookup.Provider wrapperLookup, RecipeOutput recipeOutput, Item inputBlock,
                                          Item inputDye, Item result) {
        DyeingMachineRecipeJsonBuilder.create(wrapperLookup.lookupOrThrow(Registries.ITEM), result, inputDye, inputBlock)
                .save(recipeOutput, ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(result)));
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider wrapperLookup,
                                                           @NonNull BootstrapContext<Recipe<?>> recipeContext,
                                                           @NonNull BootstrapContext<Advancement> advancementContext) {
        return new RecipeProvider(recipeContext, advancementContext) {
            @Override
            public void buildRecipes() {
                // Recipes for concrete powders in dyeing machine
                for (int i = 0; i < AlphaesUtils.getAllDyes().length; i++) {
                    offerDyeingMachineRecipe(wrapperLookup, output, AlphaesTags.Items.CONCRETE_POWDER_BLOCKS,
                            AlphaesUtils.getAllDyes()[i], AlphaesUtils.getAllConcrete()[i]);
                }
                // Recipe for concrete with bars
                for (int i = 0; i < AlphaesUtils.getAllDyes().length; i++) {
                    offerDyeingMachineRecipe(wrapperLookup, output, AlphaesTags.Items.LETTER_POWDER_BLOCKS,
                            AlphaesUtils.getAllDyes()[i], AlphaesUtils.getAllConcretesWithBarsBlockItems()[i]);
                }
                // Recipe for letter concrete
                for (int i = 0; i < AlphaesUtils.getAllDyes().length; i++) {
                    var result = AlphaesUtils.getAllLetterConcretesBlockItems()[i];
                    var inputFarba = AlphaesUtils.getAllDyes()[i];
                    var inputConcrete = AlphaesUtils.getAllConcretesWithBarsBlockItems()[i];
                    shapeless(RecipeCategory.DECORATIONS, result)
                            .requires(inputFarba)
                            .requires(inputConcrete)
                            .unlockedBy(getHasName(inputFarba), has(inputFarba))
                            .unlockedBy(getHasName(inputConcrete), has(inputConcrete))
                            .save(output);
                }
                // Recipes for letters blocks from any concrete color
                for (BlockItem letterBlock : AlphaesUtils.getAllLetterBlockItems()) {
                    for (Item concrete : AlphaesUtils.getAllConcrete()) {
                        stonecutterResultFromBase(RecipeCategory.DECORATIONS, letterBlock, concrete);
                    }
                }
                // Recipe for iron fence
                shaped(RecipeCategory.DECORATIONS, TechBlockItems.IRON_FENCE, 2)
                        .pattern("IBI")
                        .pattern("IBI")
                        .define('I', Items.IRON_INGOT)
                        .define('B', Items.IRON_BARS)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .unlockedBy(getHasName(Items.IRON_BARS), has(Items.IRON_BARS))
                        .save(output);
                // Recipe for iron fence gate
                shaped(RecipeCategory.DECORATIONS, TechBlockItems.IRON_FENCE_GATE, 2)
                        .pattern("IBI")
                        .pattern("I I")
                        .define('I', Items.IRON_INGOT)
                        .define('B', Items.IRON_BLOCK)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .unlockedBy(getHasName(Items.IRON_BLOCK), has(Items.IRON_BLOCK))
                        .save(output);
                // Recipes from strikethrough block
                shapeless(RecipeCategory.DECORATIONS, Items.ITEM_FRAME)
                        .requires(TechBlockItems.STRIKETHROUGH_BLOCK)
                        .requires(Items.LEATHER)
                        .unlockedBy(getHasName(TechBlockItems.STRIKETHROUGH_BLOCK),
                                has(TechBlockItems.STRIKETHROUGH_BLOCK))
                        .unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
                        .save(output);
                shapeless(RecipeCategory.DECORATIONS, Items.PAINTING)
                        .requires(TechBlockItems.STRIKETHROUGH_BLOCK)
                        .requires(ItemTags.WOOL)
                        .unlockedBy(getHasName(TechBlockItems.STRIKETHROUGH_BLOCK),
                                has(TechBlockItems.STRIKETHROUGH_BLOCK))
                        .unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
                        .save(output);
                // Recipe for letter powders
                for (int i = 0; i < AlphaesUtils.getAllDyes().length; i++) {
                    var result = AlphaesUtils.getAllLetterPowdersBlockItems()[i];
                    var input = AlphaesUtils.getAllConcretePowders()[i];
                    shapeless(RecipeCategory.DECORATIONS, result)
                            .requires(input)
                            .requires(Items.IRON_BARS)
                            .unlockedBy(getHasName(input), has(input))
                            .unlockedBy(getHasName(Items.IRON_BARS), has(Items.IRON_BARS))
                            .save(output);
                }
                // Special recipes for strikethrough block
                SpecialRecipeBuilder.special(CreateStrikethroughBlockRecipe::new)
                        .save(output, "create_strikethrough_block");
                SpecialRecipeBuilder.special(DyeStrikethroughBlockRecipe::new)
                        .save(output, "dye_strikethrough_block");
                // Recipe for dyeing machine
                shaped(RecipeCategory.DECORATIONS, TechBlockItems.DYEING_MACHINE)
                        .pattern("ILI")
                        .pattern("PWR")
                        .pattern("IBI")
                        .define('W', Items.BUCKET)
                        .define('L', ItemTags.LOGS)
                        .define('I', Items.IRON_INGOT)
                        .define('R', Items.REDSTONE)
                        .define('B', Items.BARREL)
                        .define('P', Items.GLASS_PANE)
                        .unlockedBy(getHasName(Items.BUCKET), has(Items.BUCKET))
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .unlockedBy(getHasName(Items.BARREL), has(Items.BARREL))
                        .unlockedBy(getHasName(Items.GLASS_PANE), has(Items.GLASS_PANE))
                        .save(output);
            }
        };
    }

    @Override
    public @NonNull String getName() {
        return "OpenLetters Recipes";
    }
}
