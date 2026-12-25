package com.ortodontalio.alphaesletters;

import com.ortodontalio.alphaesletters.client.TintRegistries;
import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.entity.LetterBasicEntity;
import com.ortodontalio.alphaesletters.handlers.DyeingMachineScreen;
import com.ortodontalio.alphaesletters.handlers.DyeingMachineScreenHandler;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jspecify.annotations.NonNull;

import java.util.List;

import static com.ortodontalio.alphaesletters.common.HasColor.COLOR;
import static com.ortodontalio.alphaesletters.tech.TechBlocks.STRIKETHROUGH_BLOCK;

@Environment(EnvType.CLIENT)
public class AlphaesLettersClient implements ClientModInitializer {

    @SuppressWarnings({"deprecation", "unchecked"})
    @Override
    public void onInitializeClient() {
        MenuScreens.ScreenConstructor<?, ?> constructor =
                (MenuScreens.ScreenConstructor<DyeingMachineScreenHandler, DyeingMachineScreen>) DyeingMachineScreen::new;
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "dyeing_machine"),
                constructor);

        var coloredBlocks = AlphaesUtils.getAllLetterBlocks();
        BlockColorRegistry.register(List.of(
                new BlockTintSource() {
                    @Override
                    public int color(BlockState state) {
                        return MapColor.DYE_TO_DEFAULT_COLOR.pick(state.getValue(COLOR))
                                .calculateARGBColor(MapColor.Brightness.HIGH);
                    }

                    @Override
                    public int colorAsTerrainParticle(@NonNull BlockState state,
                                                      @NonNull BlockAndTintGetter view,
                                                      @NonNull BlockPos pos) {
                        BlockEntity be = view.getBlockEntity(pos);
                        if (be instanceof LetterBasicEntity letterBE) {
                            if (state.getValue(LetterBasic.HAS_COVER)) {
                                return MapColor.DYE_TO_DEFAULT_COLOR.pick(letterBE.getCoverColor())
                                        .calculateARGBColor(MapColor.Brightness.HIGH);
                            }
                        }
                        return color(state);
                    }
                },
                new BlockTintSource() {
                    @Override
                    public int color(@NonNull BlockState state) {
                        return -1;
                    }

                    @Override
                    public int colorInWorld(@NonNull BlockState state,
                                            @NonNull BlockAndTintGetter view,
                                            @NonNull BlockPos pos) {
                        BlockEntity be = view.getBlockEntity(pos);
                        if (be instanceof LetterBasicEntity letterBE) {
                            if (state.getValue(LetterBasic.HAS_COVER)) {
                                return MapColor.DYE_TO_DEFAULT_COLOR.pick(letterBE.getCoverColor())
                                        .calculateARGBColor(MapColor.Brightness.HIGH);
                            }
                        }
                        return -1;
                    }
                }
        ), coloredBlocks.toArray(Block[]::new));
        BlockColorRegistry.register(List.of(
                new BlockTintSource() {
                    @Override
                    public int color(BlockState state) {
                        return MapColor.DYE_TO_DEFAULT_COLOR.pick(state.getValue(COLOR))
                                .calculateARGBColor(MapColor.Brightness.HIGH);
                    }

                    @Override
                    public int colorAsTerrainParticle(@NonNull BlockState state,
                                                      @NonNull BlockAndTintGetter view,
                                                      @NonNull BlockPos pos) {
                        return color(state);
                    }
                }
        ), STRIKETHROUGH_BLOCK);
        coloredBlocks.add(STRIKETHROUGH_BLOCK);
        TintRegistries.registerAll();
        // BlockRenderLayerMap removed in MC 26.1 - new render pipeline handles transparency differently

        // Register Addon Virtual ResourcePack
        ModContainer modContainer = FabricLoader.getInstance()
                .getModContainer(AlphaesLetters.MOD_ID)
                .orElseThrow(() -> new RuntimeException("Mod container not found"));
        ResourceManagerHelper.registerBuiltinResourcePack(
                Identifier.fromNamespaceAndPath(AlphaesLetters.MOD_ID, "openletters_generated"),
                modContainer,
                ResourcePackActivationType.ALWAYS_ENABLED
        );
    }
}
