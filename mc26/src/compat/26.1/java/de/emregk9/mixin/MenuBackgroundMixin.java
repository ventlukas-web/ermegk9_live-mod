package de.emregk9.mixin;

import de.emregk9.ui.JScreen;
import de.emregk9.visual.MenuDesign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Menue-Hintergruende und Hauptmenue im Emre-Design. */
@Mixin(Screen.class)
public abstract class MenuBackgroundMixin {
    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void emre$bg(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            Object self = this;
            if (self instanceof JScreen || self instanceof AbstractContainerScreen<?>) return;
            Screen s = (Screen) self;
            boolean title = self instanceof TitleScreen;
            if (title ? !MenuDesign.title() : !MenuDesign.backgrounds()) return;
            MenuDesign.background(ctx, s.width, s.height, !title && Minecraft.getInstance().level != null ? 0x90 : 255);
            ci.cancel();
        } catch (Throwable ignored) {}
    }

    @Inject(method = "extractPanorama", at = @At("HEAD"), cancellable = true, require = 0)
    private void emre$panorama(GuiGraphicsExtractor ctx, float delta, CallbackInfo ci) {
        try {
            Screen s = (Screen) (Object) this;
            if (s instanceof TitleScreen ? !MenuDesign.title() : !MenuDesign.backgrounds()) return;
            MenuDesign.background(ctx, s.width, s.height, 255);
            ci.cancel();
        } catch (Throwable ignored) {}
    }
}
