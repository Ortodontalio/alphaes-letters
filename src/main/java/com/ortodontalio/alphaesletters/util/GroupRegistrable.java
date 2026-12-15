package com.ortodontalio.alphaesletters.util;

import com.ortodontalio.alphaesletters.AlphaesLetters;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public interface GroupRegistrable {

    Logger LOGGER = Logger.getLogger(GroupRegistrable.class.getName());
    String ADD_TO_GROUP_ERR = "BlockItem hasn't been added to group %s during the next error: %s";
    String GROUP_REGISTER_PATTERN = "itemGroup.alphaesletters.%s";

    default void registerGroup(BlockItem iconBlock) {
        String groupName = getClass().getSimpleName().toLowerCase(Locale.ROOT);
        String key = String.format(GROUP_REGISTER_PATTERN, groupName);
        List<Field> fields = List.of(this.getClass().getDeclaredFields());
        CreativeModeTab groupToRegister = new CreativeModeTab.Builder(CreativeModeTab.Row.TOP, 0)
                .icon(() -> new ItemStack(iconBlock))
                .displayItems((context, entries) -> {
                    for (Field field : fields) {
                        try {
                            BlockItem block = (BlockItem) field.get(null);
                            entries.accept(block);
                        } catch (Exception e) {
                            LOGGER.log(Level.SEVERE, String.format(ADD_TO_GROUP_ERR, groupName, e.getMessage()));
                        }
                    }
                })
                .title(Component.translatable(key))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, groupName)),
                groupToRegister);
    }
}
