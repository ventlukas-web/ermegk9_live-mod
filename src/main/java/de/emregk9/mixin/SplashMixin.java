package de.emregk9.mixin;

import de.emregk9.visual.MenuDesign;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ladebildschirm im Emre-Design: wird ueber den Mojang-Ladebildschirm gezeichnet und blendet mit ihm aus. */
@Mixin(SplashOverlay.class)
public abstract class SplashMixin {
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void emre$splash(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            if (!MenuDesign.splash()) return;
            float alpha = 1f;
            if (reloadCompleteTime > -1L) alpha = 1f - (System.currentTimeMillis() - reloadCompleteTime) / 1000f;
            MenuDesign.splash(ctx, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), progress, alpha);
        } catch (Throwable ignored) {}
    }
}
