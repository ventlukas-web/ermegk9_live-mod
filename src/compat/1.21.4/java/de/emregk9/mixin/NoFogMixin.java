package de.emregk9.mixin;

import de.emregk9.visual.NoFog;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Fog;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NoFog: Nebel sehr weit weg schieben. */
@Mixin(BackgroundRenderer.class)
public abstract class NoFogMixin {
    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true, require = 0)
    private static void emre$fog(CallbackInfoReturnable<Fog> cir) {
        Fog f = cir.getReturnValue();
        if (f == null || NoFog.far(f.start(), false) == f.start()) return;
        cir.setReturnValue(new Fog(NoFog.far(f.start(), false), NoFog.far(f.end(), true), f.shape(), f.red(), f.green(), f.blue(), f.alpha()));
    }
}
