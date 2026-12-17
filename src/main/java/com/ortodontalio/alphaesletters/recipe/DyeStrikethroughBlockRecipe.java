package com.ortodontalio.alphaesletters.recipe;

import com.ortodontalio.alphaesletters.tech.StrikethroughBlock;
import com.ortodontalio.alphaesletters.tech.TechBlockItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public class DyeStrikethroughBlockRecipe extends CustomRecipe {

    public DyeStrikethroughBlockRecipe() {
        super();
    }

    @Override
    public boolean matches(CraftingInput input, @NonNull Level world) {
        if (input.size() < 2) {
            return false;
        }
        boolean foundFrame = false;
        boolean foundDye = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty())
                continue;
            if (stack.is(TechBlockItems.STRIKETHROUGH_BLOCK)) {
                if (foundFrame) return false;
                foundFrame = true;
                continue;
            }
            if (stack.getItem() instanceof DyeItem) {
                if (foundDye) return false;
                foundDye = true;
                continue;
            }
            return false;
        }
        return foundFrame;
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        ItemStack frame = ItemStack.EMPTY;
        DyeColor color = DyeColor.WHITE;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof DyeItem) {
                color = getDyeColorFromItem(stack.getItem());
            } else if (stack.is(TechBlockItems.STRIKETHROUGH_BLOCK)) {
                frame = stack.copyWithCount(1);
            }
        }
        BlockItemStateProperties component = frame.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        if (component.get(StrikethroughBlock.COLOR) == color) {
            return ItemStack.EMPTY;
        }
        component = component.with(StrikethroughBlock.COLOR, color);
        frame.set(DataComponents.BLOCK_STATE, component);
        return frame;
    }

    @Override
    public @NonNull RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return AlphaesRecipes.FRAME_DYE_RECIPE;
    }

    private static DyeColor getDyeColorFromItem(net.minecraft.world.item.Item item) {
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();
        String colorName = path.replace("_dye", "");
        return DyeColor.byName(colorName, DyeColor.WHITE);
    }
}
