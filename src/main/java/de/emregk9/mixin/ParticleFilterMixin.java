package de.emregk9.mixin;

import de.emregk9.visual.ParticleFilter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleFilterMixin {
    @Inject(method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;",
        at = @At("HEAD"), cancellable = true, require = 0)
    private void emre$filter(ParticleOptions e, double x, double y, double z, double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        try { if (ParticleFilter.hide(e)) cir.setReturnValue(null); } catch (Throwable ignored) {}
    }
}
