package com.ortodontalio.alphaesletters.common;

import net.minecraft.resources.ResourceKey;

public interface Registrable<T> {
    ResourceKey<T> getRegistryKey();
}
