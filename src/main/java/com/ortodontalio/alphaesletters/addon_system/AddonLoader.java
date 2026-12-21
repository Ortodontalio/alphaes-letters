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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Deprecated(forRemoval = true)
public class AddonLoader {

    private static final String ITEM_MODEL_TEMPLATE = """
            {
              "model": {
                "type": "minecraft:model",
                "model": "alphaesletters:block/%1$s",
                "tints": [
                  {
                    "type": "alphaesletters:multi_color_tint"
                  }
                ]
              }
            }
            """;
    private static final String BLOCK_STATE_TEMPLATE = "mod_data/blockstates_template.json";
    private static final String LOOT_TABLE_TEMPLATE = "mod_data/loot_table_template.json";
    private static final String RECIPE_DEF_TEMPLATE = "mod_data/recipe_def_template.json";
    private static final String RECIPE_CONF_TEMPLATE = "mod_data/recipe_conf_template.json";
    private static final String AUTHOR_TOOLTIP = "blockProperty.alphaesletters.author";
    private static final String VERSION_TOOLTIP = "blockProperty.alphaesletters.version";
    private static final List<Block> ADDONS = new ArrayList<>();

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
                    .map(AddonLoader::extractModelFromJson)
                    .filter(Objects::nonNull)
                    .map(addon -> {
                        if (generateBlockJsonFromModel(addon) &&
                                generateItemJson(addon) &&
                                generateBlockStateJson(addon) &&
                                generateLootTableJson(addon) &&
                                generateRecipeDefJson(addon) &&
                                generateRecipeConfJson(addon)) {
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
        } catch (IOException ignored) {
        }
    }

    public static List<Block> getAddonsBlocks() {
        return new ArrayList<>(ADDONS);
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

    private static boolean appendBlocksToTagFromJson(String path, List<Block> addons) {
        try {
            var resources = AddonLoader.class.getResource(path).toURI();
            var file = Path.of(resources);
            var tagInfo = GSON.fromJson(Files.readString(file), TagModel.class);
            tagInfo.addValues(addons.stream()
                    .map(ad -> BuiltInRegistries.BLOCK.getKey(ad).toString())
                    .collect(Collectors.toSet()));
            Files.writeString(file, GSON.toJson(tagInfo), StandardOpenOption.TRUNCATE_EXISTING);
            return true;
        } catch (IOException | URISyntaxException ignored) {
            return false;
        }
    }

    private static boolean generateBlockJsonFromModel(Addon addon) {
        return generateJson(addon, "/assets/alphaesletters/models/block",
                GSON.toJson(addon.model()).toLowerCase());
    }

    private static boolean generateItemJson(Addon addon) {
        return generateJson(addon, "/assets/alphaesletters/items", String.format(ITEM_MODEL_TEMPLATE,
                getAddonNameWithoutExtension(addon)));
    }

    private static boolean generateBlockStateJson(Addon addon) {
        return generateJson(addon, "/assets/alphaesletters/blockstates", String.format(Objects
                        .requireNonNull(readJsonFromResources(BLOCK_STATE_TEMPLATE)),
                getAddonNameWithoutExtension(addon)));
    }

    private static boolean generateLootTableJson(Addon addon) {
        return generateJson(addon, "/data/alphaesletters/loot_table/blocks", String.format(Objects
                        .requireNonNull(readJsonFromResources(LOOT_TABLE_TEMPLATE)),
                getAddonNameWithoutExtension(addon)));
    }

    private static boolean generateRecipeDefJson(Addon addon) {
        return generateJson(addon, "/data/alphaesletters/recipe", String.format(Objects
                        .requireNonNull(readJsonFromResources(RECIPE_DEF_TEMPLATE)),
                getAddonNameWithoutExtension(addon)));
    }

    private static boolean generateRecipeConfJson(Addon addon) {
        return generateJson(addon, "/data/alphaesletters/advancement/recipes/decorations", String.format(Objects
                        .requireNonNull(readJsonFromResources(RECIPE_CONF_TEMPLATE)),
                getAddonNameWithoutExtension(addon)));
    }

    private static String readJsonFromResources(String fileName) {
        try (InputStream inputStream = JsonReader.class
                .getClassLoader()
                .getResourceAsStream(fileName)) {
            return IOUtils.toString(Objects.requireNonNull(inputStream), StandardCharsets.UTF_8);
        } catch (Exception _) {
        }
        return null;
    }

    private static boolean generateJson(Addon addon, String path, String content) {
        try {
            var resources = AddonLoader.class.getResource(path).toURI();
            var outputFile = Paths.get(Paths.get(resources).toString(), addon.addonName()).toFile();
            outputFile.createNewFile();
            Files.writeString(outputFile.toPath(), content, StandardOpenOption.TRUNCATE_EXISTING);
            return true;
        } catch (IOException | URISyntaxException ignored) {
            return false;
        }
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
        Registry.register(BuiltInRegistries.ITEM, ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, letterId)),
                newItem);
        return newBlock;
    }

    private static @NotNull String getAddonNameWithoutExtension(Addon addon) {
        return addon.addonName().replace(".json", "");
    }
}
