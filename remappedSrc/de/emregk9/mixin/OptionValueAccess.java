package de.emregk9.mixin;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Direkter Zugriff auf den Wert einer Option (Helligkeit ueber 100 % fuer Fullbright). */
@Mixin(OptionInstance.class)
public interface OptionValueAccess {
    @Accessor("value")
    void emre$forceValue(Object value);
}
