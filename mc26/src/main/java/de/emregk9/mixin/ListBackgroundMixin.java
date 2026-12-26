package de.emregk9.mixin;

import de.emregk9.Gfx;
import de.emregk9.visual.MenuDesign;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Listen (Welten, Server, Optionen): dunkle Emre-Flaeche statt Erde/Trennlinien. */
@Mixin(AbstractSelectionList.class)
public abstract class ListBackgroundMixin {
    @Inject(method = "extractListBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void emre$list(GuiGraphicsExtractor ctx, CallbackInfo ci) {
        try {
            if (!MenuDesign.backgrounds()) return;
            AbstractSelectionList<?> w = (AbstractSelectionList<?>) (Object) this;
            Gfx.apply();
            Gfx.box(ctx, w.getX(), w.getY(), w.getWidth(), w.getHeight(), Gfx.alpha(0xFF000000 | Gfx.BG, 0x70), Gfx.LINE);
            ci.cancel();
        } catch (Throwable ignored) {}
    }

    @Inject(method = "extractListSeparators", at = @At("HEAD"), cancellable = true, require = 0)
    private void emre$seps(GuiGraphicsExtractor ctx, CallbackInfo ci) {
        if (MenuDesign.backgrounds()) ci.cancel();
    }
}
