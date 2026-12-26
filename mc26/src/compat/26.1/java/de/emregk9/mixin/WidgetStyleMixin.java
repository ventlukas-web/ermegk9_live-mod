package de.emregk9.mixin;

import de.emregk9.ui.JScreen;
import de.emregk9.visual.MenuDesign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.LockIconButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft-Buttons und -Slider im Emre-Design (Icon-Buttons bleiben wie sie sind). */
@Mixin(AbstractWidget.class)
public abstract class WidgetStyleMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true, require = 0)
    private void emre$style(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            if (!MenuDesign.buttons()) return;
            if (de.emregk9.C.screen(Minecraft.getInstance()) instanceof JScreen) return; // eigene Screens zeichnen selbst
            Object self = this;
            AbstractWidget w = (AbstractWidget) self;
            boolean button = (self instanceof Button && !(self instanceof ImageButton) && !(self instanceof LockIconButton)
                && !w.getMessage().getString().isEmpty()) || self instanceof CycleButton;
            if (w.getWidth() <= 24 || w.getHeight() < 14) return; // Symbol- und Textknoepfe bleiben, wie sie sind
            if (button) { MenuDesign.button(ctx, w, mouseX, mouseY); ci.cancel(); return; }
            if (self instanceof AbstractSliderButton) {
                double v = self instanceof SliderValueAccess acc ? acc.emre$value() : 0.5;
                MenuDesign.slider(ctx, w, v, mouseX, mouseY);
                ci.cancel();
            }
        } catch (Throwable ignored) {}
    }
}
