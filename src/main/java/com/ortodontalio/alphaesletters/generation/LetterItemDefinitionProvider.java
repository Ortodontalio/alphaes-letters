package com.ortodontalio.alphaesletters.generation;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ortodontalio.alphaesletters.common.LetterBasic;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class LetterItemDefinitionProvider implements DataProvider {
    private final FabricPackOutput output;

    public LetterItemDefinitionProvider(FabricPackOutput output) {
        this.output = output;
    }

    @Override
    public @NonNull CompletableFuture<?> run(@NonNull CachedOutput writer) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof LetterBasic)) continue;
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            JsonObject json = getItemsJson(id);
            Path path = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                    .resolve(id.getNamespace()).resolve("items")
                    .resolve(id.getPath() + ".json");
            futures.add(DataProvider.saveStable(writer, json, path));
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static @NotNull JsonObject getItemsJson(Identifier id) {
        JsonObject json = new JsonObject();

        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", id.getNamespace() + ":block/" + id.getPath());

        JsonArray tints = new JsonArray();
        JsonObject tint = new JsonObject();
        tint.addProperty("type", "alphaesletters:multi_color_tint");
        tints.add(tint);

        model.add("tints", tints);
        json.add("model", model);
        return json;
    }

    @Override
    public @NonNull String getName() {
        return "Letter Item Definitions";
    }
}
