package de.emregk9.mixin;

import de.emregk9.visual.MenuDesign;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ladebildschirm im Emre-Design: wird ueber den Mojang-Ladebildschirm gezeichnet und blendet mit ihm aus. */
@Mixin(LoadingOverlay.class)
public abstract class SplashMixin {
    @Shadow private float currentProgress;
    @Shadow private long fadeOutStart;

    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void emre$splash(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            if (!MenuDesign.splash()) return;
            float alpha = 1f;
            if (fadeOutStart > -1L) alpha = 1f - (System.currentTimeMillis() - fadeOutStart) / 1000f;
            MenuDesign.splash(ctx, ctx.guiWidth(), ctx.guiHeight(), currentProgress, alpha);
        } catch (Throwable ignored) {}
    }
}
