package com.ortodontalio.alphaesletters.handlers;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import static com.ortodontalio.alphaesletters.AlphaesLetters.MOD_ID;

public class AlphaesScreenHandlers {

    private AlphaesScreenHandlers() {
    }

    public static final MenuType<DyeingMachineScreenHandler> DYEING_MACHINE_SCREEN_HANDLER =
            register("dyeing_machine", DyeingMachineScreenHandler::new, BlockPositionPayload.STREAM_CODEC);

    private static <T extends AbstractContainerMenu, D extends CustomPacketPayload> MenuType<T> register(String id,
                                                                                                         ExtendedMenuType.ExtendedFactory<T, D> factory, StreamCodec<? super RegistryFriendlyByteBuf, D> codec) {
        return Registry.register(BuiltInRegistries.MENU, ResourceKey.create(Registries.MENU, Identifier.fromNamespaceAndPath(MOD_ID, id)),
                new ExtendedMenuType<>(factory, codec));
    }

    public static void registerAll() {
        // Empty, since all screens have been registered in static way.
    }
}
