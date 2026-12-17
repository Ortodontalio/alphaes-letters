package com.ortodontalio.alphaesletters.recipe;

import com.ortodontalio.alphaesletters.tech.StrikethroughBlock;
import com.ortodontalio.alphaesletters.tech.TechBlockItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public class CreateStrikethroughBlockRecipe extends CustomRecipe {

    public CreateStrikethroughBlockRecipe() {
        super();
    }

    @Override
    public boolean matches(CraftingInput input, @NonNull Level world) {
        if (input.size() != 9) {
            return false;
        }
        DyeItem dye = null;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (slot == 4) {
                if (!(stack.getItem() instanceof DyeItem dyeItem)) {
                    return false;
                }
                dye = dyeItem;
                continue;
            }
            if (!stack.is(Items.STICK)) {
                return false;
            }
        }
        return dye != null;
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        DyeColor color = getDyeColorFromItem(input.getItem(4).getItem());
        ItemStack result = new ItemStack(TechBlockItems.STRIKETHROUGH_BLOCK, 2);
        BlockItemStateProperties component = BlockItemStateProperties.EMPTY
                .with(StrikethroughBlock.COLOR, color);
        result.set(DataComponents.BLOCK_STATE, component);
        return result;
    }

    @Override
    public @NonNull RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return AlphaesRecipes.CREATE_FRAME_RECIPE;
    }

    private static DyeColor getDyeColorFromItem(net.minecraft.world.item.Item item) {
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();
        String colorName = path.replace("_dye", "");
        return DyeColor.byName(colorName, DyeColor.WHITE);
    }
}
