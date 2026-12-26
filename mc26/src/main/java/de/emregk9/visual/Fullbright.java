package de.emregk9.visual;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.mixin.OptionValueAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

/** Echtes Fullbright: Helligkeit weit ueber das Menue-Maximum, kein Nachtsicht-Effekt. */
public class Fullbright extends Feature {
    private double before = -1;

    public Fullbright() {
        super("fullbright", "Fullbright", "Alles hell – ohne Nachtsicht-Trank.", Category.VISUALS, false);
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.options == null) return;
        OptionInstance<Double> g = mc.options.gamma();
        if (before < 0) before = g.get() > 1.0 ? 1.0 : g.get();
        if (g.get() < 15.0) ((OptionValueAccess) (Object) g).emre$forceValue(16.0);
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;
        OptionInstance<Double> g = mc.options.gamma();
        ((OptionValueAccess) (Object) g).emre$forceValue(before < 0 ? 1.0 : before);
        before = -1;
    }
}
