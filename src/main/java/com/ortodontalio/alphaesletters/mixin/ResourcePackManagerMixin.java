package com.ortodontalio.alphaesletters.mixin;

import com.ortodontalio.alphaesletters.addon_system.AddonResourceLoader;
import com.ortodontalio.alphaesletters.addon_system.AddonResourcePack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.world.flag.FeatureFlagSet;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Arrays;
import java.util.List;

@Mixin(PackRepository.class)
public abstract class ResourcePackManagerMixin {

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "sources")
    private static RepositorySource[] addOpenLettersProvider(RepositorySource[] sources) {
        RepositorySource[] newProviders = Arrays.copyOf(sources, sources.length + 1);
        newProviders[sources.length] = consumer -> {
            AddonResourcePack addonPack = AddonResourceLoader.GENERATED_PACK;
            PackLocationInfo locationInfo = addonPack.location();

            Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
                @Override
                public @NonNull PackResources openPrimary(@NonNull PackLocationInfo info) {
                    return addonPack;
                }

                @Override
                public @NonNull PackResources openFull(@NonNull PackLocationInfo info, Pack.@NonNull Metadata metadata) {
                    return addonPack;
                }
            };

            Pack pack = getPack(locationInfo, supplier);
            consumer.accept(pack);
        };
        return newProviders;
    }

    @Unique
    private static @NonNull Pack getPack(PackLocationInfo locationInfo, Pack.ResourcesSupplier supplier) {
        Pack.Metadata metadata = new Pack.Metadata(
                Component.literal("OpenLetters Addons Resources"),
                PackCompatibility.COMPATIBLE,
                FeatureFlagSet.of(),
                List.of()
        );

        PackSelectionConfig selectionConfig = new PackSelectionConfig(
                true,
                Pack.Position.TOP,
                true
        );

        return new Pack(locationInfo, supplier, metadata, selectionConfig);
    }
}
