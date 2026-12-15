package com.ortodontalio.alphaesletters.mixin;

import com.ortodontalio.alphaesletters.addon_system.AddonResourceLoader;
import com.ortodontalio.alphaesletters.addon_system.AddonResourcePack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Arrays;

@Mixin(PackRepository.class)
public abstract class ResourcePackManagerMixin {

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static RepositorySource[] addOpenLettersProvider(RepositorySource[] original) {
        RepositorySource[] newProviders = Arrays.copyOf(original, original.length + 1);
        newProviders[original.length] = profileAdder -> {
            AddonResourcePack pack = AddonResourceLoader.GENERATED_PACK;
            // Simplified - the full implementation would need to create a Pack profile
            // This is a placeholder that may need further adjustment for MC 26.1 API
        };
        return newProviders;
    }
}
