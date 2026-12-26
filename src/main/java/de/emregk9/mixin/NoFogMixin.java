package de.emregk9.mixin;

import de.emregk9.visual.NoFog;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** NoFog: Nebel-Start und -Ende sehr weit weg schieben (Welt, Wasser, Lava, Himmel, Wolken). */
@Mixin(FogRenderer.class)
public abstract class NoFogMixin {
    private static final String APPLY = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V";

    @ModifyVariable(method = APPLY, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float emre$a(float v) { return NoFog.far(v, false); }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private float emre$b(float v) { return NoFog.far(v, true); }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
    private float emre$c(float v) { return NoFog.far(v, false); }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 0)
    private float emre$d(float v) { return NoFog.far(v, true); }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), argsOnly = true, ordinal = 4, require = 0)
    private float emre$e(float v) { return NoFog.far(v, true); }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), argsOnly = true, ordinal = 5, require = 0)
    private float emre$f(float v) { return NoFog.far(v, true); }
}
