package com.ortodontalio.alphaesletters.mixin;

import com.ortodontalio.alphaesletters.addon_system.AddonResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void render(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        var text = Component.translatable("title.alphaesletters.addons_counter",
                AddonResourceLoader.getAddonsBlocks().size());
        int textWidth = font.width(text);
        int xPos = width - textWidth - 2;
        int yPos = height - 22;
        context.text(font, text, xPos, yPos, 0xFFFFFF);
    }
}
