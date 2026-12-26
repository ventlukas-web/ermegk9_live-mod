package de.emregk9.mixin;

import de.emregk9.visual.NoFog;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NoFog: Nebel-Start und -Ende sehr weit weg schieben (Welt, Wasser, Lava, Himmel, Wolken). */
@Mixin(FogRenderer.class)
public abstract class NoFogMixin {
    @Inject(method = "setupFog", at = @At("RETURN"), require = 0)
    private void emre$fog(CallbackInfoReturnable<FogData> cir) {
        FogData f = cir.getReturnValue();
        if (f == null) return;
        f.environmentalStart = NoFog.far(f.environmentalStart, false);
        f.environmentalEnd = NoFog.far(f.environmentalEnd, true);
        f.renderDistanceStart = NoFog.far(f.renderDistanceStart, false);
        f.renderDistanceEnd = NoFog.far(f.renderDistanceEnd, true);
        f.skyEnd = NoFog.far(f.skyEnd, true);
        f.cloudEnd = NoFog.far(f.cloudEnd, true);
    }
}
