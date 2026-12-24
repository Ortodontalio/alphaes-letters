package com.ortodontalio.alphaesletters.addon_system;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.addon_system.models.Addon;
import com.ortodontalio.alphaesletters.addon_system.models.MinecraftModel;
import com.ortodontalio.alphaesletters.addon_system.models.TagModel;
import com.ortodontalio.alphaesletters.codegen.GroupRegistrator;
import com.ortodontalio.alphaesletters.common.LetterBasic;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AddonResourceLoader {
    public static final AddonResourcePack GENERATED_PACK = new AddonResourcePack("openletters_generated");
    private static final String ITEM_MODEL_TEMPLATE = "/mod_data/items_template.json";
    private static final String BLOCK_STATE_TEMPLATE = "/mod_data/blockstates_template.json";
    private static final String LOOT_TABLE_TEMPLATE = "/mod_data/loot_table_template.json";
    private static final String RECIPE_DEF_TEMPLATE = "/mod_data/recipe_def_template.json";
    private static final String RECIPE_CONF_TEMPLATE = "/mod_data/recipe_conf_template.json";
    private static final String AUTHOR_TOOLTIP = "blockProperty.alphaesletters.author";
    private static final String VERSION_TOOLTIP = "blockProperty.alphaesletters.version";
    private static final List<Block> ADDONS = new ArrayList<>();
    private static final String CONCRETE_POSTFIX = "_concrete";
    private static final String FROM_APPENDIX = "_from_";
    private static final String STONECUTTING_POSTFIX = "_stonecutting";

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Direction.class, new TypeAdapter<Direction>() {
                @Override
                public void write(JsonWriter out, Direction value) throws IOException {
                    out.value(value.getSerializedName());
                }

                @Override
                public Direction read(JsonReader in) throws IOException {
                    String name = in.nextString();
                    return Direction.byName(name);
                }
            })
            .create();

    public static void checkAddonFolder() {
        var addonsPath = new File("./mods/openletters");
        addonsPath.mkdir();
        try (Stream<Path> addons = Files.walk(Paths.get(addonsPath.getPath()))) {
            var addonsBlocks = addons
                    .filter(addon -> addon.getFileName().toString().endsWith(".json"))
                    .map(AddonResourceLoader::extractModelFromJson)
                    .filter(Objects::nonNull)
                    .map(addon -> {
                        String addonName = getAddonNameWithoutExtension(addon);
                        if (generateBlockJsonFromModel(addon, addonName) &&
                                generateItemJson(addonName) &&
                                generateBlockStateJson(addonName) &&
                                generateLootTableJson(addonName) &&
                                generateRecipeDefJson(addonName) &&
                                generateRecipeConfJson(addonName)) {
                            return registerAddonLetter(addon);
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .toList();
            GroupRegistrator.registerGroup("letters_addon", addonsBlocks.stream()
                    .map(Block::asItem)
                    .toList());
            ADDONS.clear();
            ADDONS.addAll(addonsBlocks);
            if (!ADDONS.isEmpty()) {
                appendBlocksToTagFromJson("/data/minecraft/tags/block/mineable/pickaxe.json");
                appendBlocksToTagFromJson("/data/minecraft/tags/block/needs_iron_tool.json");
            }
        } catch (IOException ignored) {
        }
    }

    private static void appendBlocksToTagFromJson(String path) {
        try {
            TagModel tagModel = new TagModel();
            tagModel.setValues(ADDONS.stream()
                    .map(ad -> BuiltInRegistries.BLOCK.getKey(ad).toString())
                    .collect(Collectors.toSet()));
            registerJson(path, GSON.toJson(tagModel));
        } catch (Exception ignored) {
        }
    }

    private static boolean generateRecipeConfJson(String addonName) {
        readTemplateFromJar(RECIPE_CONF_TEMPLATE)
                .ifPresent(template -> {
                    for (DyeColor color : DyeColor.values()) {
                        String concreteId = color.getName() + CONCRETE_POSTFIX;
                        String recipeName = addonName + FROM_APPENDIX + concreteId + STONECUTTING_POSTFIX;
                        String formatted = String.format(template, recipeName, concreteId);
                        registerJson(formatPath("/data/alphaesletters/advancement/recipes/decorations", recipeName),
                                formatted);
                    }
                });
        return true;
    }

    private static boolean generateRecipeDefJson(String addonName) {
        readTemplateFromJar(RECIPE_DEF_TEMPLATE)
                .ifPresent(template -> {
                    for (DyeColor color : DyeColor.values()) {
                        String concreteId = color.getName() + CONCRETE_POSTFIX;
                        String formatted = String.format(template, addonName)
                                .replace("minecraft:white_concrete", "minecraft:" + concreteId);
                        String recipeName = addonName + FROM_APPENDIX + concreteId + STONECUTTING_POSTFIX;
                        registerJson(formatPath("/data/alphaesletters/recipe", recipeName), formatted);
                    }
                });
        return true;
    }

    private static boolean generateLootTableJson(String addonName) {
        readTemplateFromJar(LOOT_TABLE_TEMPLATE)
                .map(str -> String.format(str, addonName))
                .ifPresent(formatted ->
                        registerJson(formatPath("/data/alphaesletters/loot_table/blocks", addonName), formatted));
        return true;
    }

    private static boolean generateBlockJsonFromModel(Addon addon, String addonName) {
        try {
            registerJson(formatPath("/assets/alphaesletters/models/block", addonName),
                    GSON.toJson(addon.model()).toLowerCase());
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    private static boolean generateItemJson(String addonName) {
        readTemplateFromJar(ITEM_MODEL_TEMPLATE)
                .map(str -> String.format(str, addonName))
                .ifPresent(formatted ->
                        registerJson(formatPath("/assets/alphaesletters/items", addonName), formatted));
        return true;
    }

    private static boolean generateBlockStateJson(String addonName) {
        readTemplateFromJar(BLOCK_STATE_TEMPLATE)
                .map(str -> String.format(str, addonName))
                .ifPresent(formatted ->
                        registerJson(formatPath("/assets/alphaesletters/blockstates", addonName), formatted));
        return true;
    }

    private static Addon extractModelFromJson(Path file) {
        try {
            var addon = new Addon("custom_" + file.getFileName().toString(),
                    GSON.fromJson(Files.readString(file), MinecraftModel.class));
            if (StringUtils.isEmpty(addon.model().getName())) {
                addon.model().setName(getAddonNameWithoutExtension(addon));
            }
            return addon;
        } catch (IOException ignored) {
            return null;
        }
    }

    private static Optional<String> readTemplateFromJar(String path) {
        try (InputStream is = AddonResourceLoader.class.getResourceAsStream(path)) {
            if (is == null) {
                return Optional.empty();
            }
            byte[] bytes = is.readAllBytes();
            return Optional.of(new String(bytes, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private static void registerJson(String path, String content) {
        GENERATED_PACK.addResource(path, content);
    }

    private static @NotNull String getAddonNameWithoutExtension(Addon addon) {
        return addon.addonName().replace(".json", "");
    }

    private static String formatPath(String path, String addonName) {
        return path + "/" + addonName + ".json";
    }

    private static LetterBasic registerAddonLetter(Addon addon) {
        String letterId = getAddonNameWithoutExtension(addon);
        var newBlock = new LetterBasic(letterId) {
            @Override
            public @NonNull MutableComponent getName() {
                return Component.literal(addon.model().getName());
            }

        };
        Registry.register(BuiltInRegistries.BLOCK, ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID,
                letterId)), newBlock);
        var newItem = new BlockItem(newBlock, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, letterId)))) {
            @Override
            public @NonNull Component getName(@NonNull ItemStack stack) {
                return Component.literal(addon.model().getName());
            }

            @SuppressWarnings("deprecation")
            @Override
            public void appendHoverText(@NonNull ItemStack stack, Item.@NonNull TooltipContext context,
                                        @NonNull TooltipDisplay tooltipDisplay,
                                        Consumer<Component> tooltip, @NonNull TooltipFlag options) {
                tooltip.accept(Component.literal(String.format(Component.translatable(AUTHOR_TOOLTIP).getString(),
                        addon.model().getAuthor())).withStyle(ChatFormatting.ITALIC));
                tooltip.accept(Component.literal(String.format(Component.translatable(VERSION_TOOLTIP).getString(),
                                addon.model().getVersion()))
                        .withStyle(ChatFormatting.ITALIC));
            }
        };
        Registry.register(BuiltInRegistries.ITEM, ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID,
                        letterId)),
                newItem);
        return newBlock;
    }

    public static List<Block> getAddonsBlocks() {
        return new ArrayList<>(ADDONS);
    }
}
