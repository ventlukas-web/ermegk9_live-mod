package de.emregk9.visual;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.mixin.OptionValueAccess;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

/** Echtes Fullbright: Helligkeit weit ueber das Menue-Maximum, kein Nachtsicht-Effekt. */
public class Fullbright extends Feature {
    private double before = -1;

    public Fullbright() {
        super("fullbright", "Fullbright", "Alles hell – ohne Nachtsicht-Trank.", Category.VISUALS, false);
    }

    @Override
    public void tick(MinecraftClient mc) {
        if (mc.options == null) return;
        SimpleOption<Double> g = mc.options.getGamma();
        if (before < 0) before = g.getValue() > 1.0 ? 1.0 : g.getValue();
        if (g.getValue() < 15.0) ((OptionValueAccess) (Object) g).emre$forceValue(16.0);
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options == null) return;
        SimpleOption<Double> g = mc.options.getGamma();
        ((OptionValueAccess) (Object) g).emre$forceValue(before < 0 ? 1.0 : before);
        before = -1;
    }
}
