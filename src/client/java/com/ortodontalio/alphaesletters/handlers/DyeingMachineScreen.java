package com.ortodontalio.alphaesletters.handlers;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import static com.ortodontalio.alphaesletters.AlphaesLetters.MOD_ID;

public class DyeingMachineScreen extends AbstractContainerScreen<DyeingMachineScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/dyeing_machine_gui.png");

    public DyeingMachineScreen(DyeingMachineScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, 176, 176);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        inventoryLabelX = 88;
        inventoryLabelY = 83;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor matrices, int mouseX, int mouseY, float delta) {
        super.extractBackground(matrices, mouseX, mouseY, delta);
        int x = leftPos;
        int y = topPos;
        matrices.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        if (menu.isCrafting()) {
            matrices.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 103, y + 44, 176, 14, menu.getScaledProgress(), 10, 256, 256);
        }

        if (menu.hasFuel()) {
            matrices.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 41, y + 42 + 14 - menu.getScaledFuelProgress(), 176,
                    14 - menu.getScaledFuelProgress(), 18, menu.getScaledFuelProgress(), 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor matrices, int mouseX, int mouseY) {
        matrices.text(font, title, titleLabelX, titleLabelY, 0xFF404040, false);
        matrices.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF404040, false);
    }

}
