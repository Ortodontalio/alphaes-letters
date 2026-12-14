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
import net.minecraft.block.Block;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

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
                    out.value(value.asString());
                }

                @Override
                public Direction read(JsonReader in) throws IOException {
                    String name = in.nextString();
                    return Direction.byId(name);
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
                    .map(ItemStack::new)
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
                    .map(ad -> Registries.BLOCK.getId(ad).toString())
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
        } catch (Exception e) {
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
            public MutableText getName() {
                return Text.literal(addon.model().getName());
            }

        };
        Registry.register(Registries.BLOCK, RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(AlphaesLetters.MOD_ID,
                letterId)), newBlock);
        var newItem = new BlockItem(newBlock, new Item.Settings()
                .registryKey(RegistryKey.of(RegistryKeys.ITEM, Identifier.of(AlphaesLetters.MOD_ID, letterId)))) {
            @Override
            public Text getName(ItemStack stack) {
                return Text.of(addon.model().getName());
            }

            @Override
            public void appendTooltip(ItemStack stack, Item.TooltipContext context,
                                      TooltipDisplayComponent tooltipDisplayComponent,
                                      Consumer<Text> tooltip, TooltipType options) {
                tooltip.accept(Text.literal(String.format(Text.translatable(AUTHOR_TOOLTIP).getString(),
                        addon.model().getAuthor())).formatted(Formatting.ITALIC));
                tooltip.accept(Text.literal(String.format(Text.translatable(VERSION_TOOLTIP).getString(),
                                addon.model().getVersion()))
                        .formatted(Formatting.ITALIC));
            }
        };
        Registry.register(Registries.ITEM, RegistryKey.of(RegistryKeys.ITEM, Identifier.of(AlphaesLetters.MOD_ID, letterId)),
                newItem);
        return newBlock;
    }

    private static @NotNull String getAddonNameWithoutExtension(Addon addon) {
        return addon.addonName().replace(".json", "");
    }
}
