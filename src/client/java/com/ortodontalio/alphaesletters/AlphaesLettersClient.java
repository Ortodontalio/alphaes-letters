package com.ortodontalio.alphaesletters;

import com.ortodontalio.alphaesletters.client.TintRegistries;
import com.ortodontalio.alphaesletters.common.LetterBasic;
import com.ortodontalio.alphaesletters.entity.LetterBasicEntity;
import com.ortodontalio.alphaesletters.handlers.AlphaesScreenHandlers;
import com.ortodontalio.alphaesletters.handlers.DyeingMachineScreen;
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
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

import static com.ortodontalio.alphaesletters.common.HasColor.COLOR;
import static com.ortodontalio.alphaesletters.tech.TechBlocks.STRIKETHROUGH_BLOCK;

@Environment(EnvType.CLIENT)
public class AlphaesLettersClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(AlphaesScreenHandlers.DYEING_MACHINE_SCREEN_HANDLER, DyeingMachineScreen::new);

        var coloredBlocks = AlphaesUtils.getAllLetterBlocks();
        BlockColorRegistry.register(List.of(
                new BlockTintSource() {
                    @Override
                    public int color(net.minecraft.world.level.block.state.BlockState state) {
                        return state.getValue(COLOR).getTextColor();
                    }

                    @Override
                    public int colorAsTerrainParticle(net.minecraft.world.level.block.state.BlockState state,
                                                      net.minecraft.client.renderer.block.BlockAndTintGetter view,
                                                      net.minecraft.core.BlockPos pos) {
                        if (view != null && pos != null) {
                            BlockEntity be = view.getBlockEntity(pos);
                            if (be instanceof LetterBasicEntity letterBE) {
                                if (state.getValue(LetterBasic.HAS_COVER)) {
                                    return letterBE.getCoverColor().getTextColor();
                                }
                            }
                        }
                        return color(state);
                    }
                },
                new BlockTintSource() {
                    @Override
                    public int color(net.minecraft.world.level.block.state.BlockState state) {
                        return -1;
                    }

                    @Override
                    public int colorInWorld(net.minecraft.world.level.block.state.BlockState state,
                                            net.minecraft.client.renderer.block.BlockAndTintGetter view,
                                            net.minecraft.core.BlockPos pos) {
                        if (view != null && pos != null) {
                            BlockEntity be = view.getBlockEntity(pos);
                            if (be instanceof LetterBasicEntity letterBE) {
                                if (state.getValue(LetterBasic.HAS_COVER)) {
                                    return letterBE.getCoverColor().getTextColor();
                                }
                            }
                        }
                        return -1;
                    }
                }
        ), coloredBlocks.toArray(Block[]::new));
        BlockColorRegistry.register(List.of(
                new BlockTintSource() {
                    @Override
                    public int color(net.minecraft.world.level.block.state.BlockState state) {
                        return state.getValue(COLOR).getTextColor();
                    }

                    @Override
                    public int colorAsTerrainParticle(net.minecraft.world.level.block.state.BlockState state,
                                                      net.minecraft.client.renderer.block.BlockAndTintGetter view,
                                                      net.minecraft.core.BlockPos pos) {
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
