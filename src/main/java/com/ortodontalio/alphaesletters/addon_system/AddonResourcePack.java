package com.ortodontalio.alphaesletters.addon_system;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class AddonResourcePack implements PackResources {
    private static final String PACK_ICON_NAME = "pack.png";
    private final Map<String, String> generatedResources = new HashMap<>();
    private final String packName;

    public AddonResourcePack(String packName) {
        this.packName = packName;
    }

    public void addResource(String path, String jsonContent) {
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        generatedResources.put(path, jsonContent);
    }

    @Override
    public void close() {
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String @NonNull ... segments) {
        String fileName = String.join("/", segments);
        if ("pack.mcmeta".equals(fileName)) {
            String json = "{\"pack\":{\"min_format\":121,\"max_format\":121,\"description\":\"Discover your world of letters!\"}}";
            return () -> new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        }

        if (PACK_ICON_NAME.equals(fileName)) {
            return () -> {
                InputStream is = AddonResourcePack.class.getResourceAsStream("/assets/alphaesletters/pack.png");
                if (is == null) {
                    throw new IOException("pack.png not found in mod resources");
                }
                return is;
            };
        }
        return null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier id) {
        String dir = type.getDirectory();
        String path = dir + "/" + id.getNamespace() + "/" + id.getPath();
        String json = generatedResources.get(path);
        return json == null ? null : () -> new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public void listResources(PackType type, @NonNull String namespace, @NonNull String prefix, @NonNull ResourceOutput consumer) {
        String dir = type.getDirectory();
        String basePath = dir + "/" + namespace + "/";
        for (Map.Entry<String, String> entry : generatedResources.entrySet()) {
            String fullPath = entry.getKey();
            if (!fullPath.startsWith(basePath)) continue;
            String relative = fullPath.substring(basePath.length());
            if (!relative.startsWith(prefix)) continue;

            Identifier id = Identifier.fromNamespaceAndPath(namespace, relative);
            consumer.accept(id, () -> new ByteArrayInputStream(entry.getValue().getBytes(StandardCharsets.UTF_8)));
        }
    }

    @Override
    public @NonNull Set<String> getNamespaces(PackType type) {
        String dir = type.getDirectory();
        return generatedResources.keySet().stream()
                .filter(path -> path.startsWith(dir + "/"))
                .map(path -> path.substring(dir.length() + 1).split("/")[0])
                .collect(Collectors.toSet());
    }

    @Override
    public @Nullable <T> T getMetadataSection(@NonNull MetadataSectionType<T> metadataSerializer) {
        IoSupplier<InputStream> supplier = getRootResource("pack.mcmeta");
        if (supplier == null) return null;
        try (InputStream is = supplier.get()) {
            JsonObject json = JsonParser.parseString(new String(is.readAllBytes(), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            if (json.has("pack")) {
                JsonObject packJson = json.getAsJsonObject("pack");
                return metadataSerializer.codec().parse(JsonOps.INSTANCE, packJson).result().orElse(null);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public @NonNull PackLocationInfo location() {
        return new PackLocationInfo(
                packName.trim(),
                Component.literal("OpenLetters Addons Resources"),
                PackSource.BUILT_IN,
                Optional.empty()
        );
    }
}
