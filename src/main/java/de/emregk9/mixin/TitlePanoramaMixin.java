package de.emregk9.mixin;

import de.emregk9.visual.MenuDesign;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bis 1.21.5 zeichnet das Hauptmenue sein Panorama selbst; in neueren Versionen gibt es diese Methode hier nicht. */
@Mixin(TitleScreen.class)
public abstract class TitlePanoramaMixin {
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void emre$title(DrawContext ctx, float delta, CallbackInfo ci) {
        try {
            if (!MenuDesign.title()) return;
            MenuDesign.background(ctx, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), 255);
            ci.cancel();
        } catch (Throwable ignored) {}
    }
}
