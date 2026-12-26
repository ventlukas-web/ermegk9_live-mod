package de.emregk9.tools;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.core.Setting;
import de.emregk9.core.Store;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

/**
 * FPS-Optimierung ueber Spieloptionen. Jede Stufe merkt sich den alten Wert und stellt ihn beim Ausschalten zurueck.
 * (Kein Ersatz fuer Sodium, aber spuerbar.)
 */
public class FpsBoost extends Feature {
    public FpsBoost() {
        super("fpsboost", "FPS-Optimierung", "Mehr FPS durch sparsamere Grafik-Optionen. Alte Werte werden gemerkt.", Category.TOOLS, false);
        opt("particles", "Partikel minimal");
        opt("shadows", "Schatten aus");
        opt("clouds", "Wolken aus");
        opt("blend", "Biom-Übergang aus");
        opt("distance", "Sichtweite max. 8");
        opt("entities", "Entity-Distanz 50 %");
        opt("fpslimit", "FPS-Limit aus, VSync aus");
    }

    private void opt(String key, String label) {
        settings.add(Setting.toggle(label, () -> Store.bool(id, key, key.equals("particles") || key.equals("shadows") || key.equals("clouds")),
            v -> { Store.put(id, key, v); apply(); }));
    }

    private boolean on(String key) {
        boolean def = key.equals("particles") || key.equals("shadows") || key.equals("clouds");
        return isOn() && Store.bool(id, key, def);
    }

    @Override public void onEnable() { apply(); }

    @Override public void onDisable() { apply(); }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setOrdinal(OptionInstance opt, int ordinal) {
        Object cur = opt.get();
        Object[] all = ((Enum<?>) cur).getDeclaringClass().getEnumConstants();
        opt.set(all[Math.max(0, Math.min(all.length - 1, ordinal))]);
    }

    private static int ordinal(OptionInstance<?> opt) { return ((Enum<?>) opt.get()).ordinal(); }

    /** Merkt den Originalwert beim ersten Einschalten (im Store unter "orig.<key>"). */
    private void remember(String key, String value) { if (!Store.has(id, "orig." + key)) Store.put(id, "orig." + key, value); }

    private String orig(String key) { return Store.str(id, "orig." + key, null); }

    private void forget(String key) { Store.put(id, "orig." + key, null); }

    public void apply() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;
        Options o = mc.options;
        try {
            if (on("particles")) { remember("particles", String.valueOf(ordinal(o.particles()))); setOrdinal(o.particles(), 99); }
            else if (orig("particles") != null) { setOrdinal(o.particles(), Integer.parseInt(orig("particles"))); forget("particles"); }

            if (on("shadows")) { remember("shadows", String.valueOf(o.entityShadows().get())); o.entityShadows().set(false); }
            else if (orig("shadows") != null) { o.entityShadows().set(Boolean.parseBoolean(orig("shadows"))); forget("shadows"); }

            if (on("clouds")) { remember("clouds", String.valueOf(ordinal(o.cloudStatus()))); setOrdinal(o.cloudStatus(), 0); }
            else if (orig("clouds") != null) { setOrdinal(o.cloudStatus(), Integer.parseInt(orig("clouds"))); forget("clouds"); }

            if (on("blend")) { remember("blend", String.valueOf(o.biomeBlendRadius().get())); o.biomeBlendRadius().set(0); }
            else if (orig("blend") != null) { o.biomeBlendRadius().set(Integer.parseInt(orig("blend"))); forget("blend"); }

            if (on("distance")) {
                remember("view", String.valueOf(o.renderDistance().get()));
                remember("sim", String.valueOf(o.simulationDistance().get()));
                o.renderDistance().set(Math.min(o.renderDistance().get(), 8));
                o.simulationDistance().set(Math.min(o.simulationDistance().get(), 6));
            } else if (orig("view") != null) {
                o.renderDistance().set(Integer.parseInt(orig("view")));
                if (orig("sim") != null) o.simulationDistance().set(Integer.parseInt(orig("sim")));
                forget("view"); forget("sim");
            }

            if (on("entities")) { remember("entities", String.valueOf(o.entityDistanceScaling().get())); o.entityDistanceScaling().set(0.5); }
            else if (orig("entities") != null) { o.entityDistanceScaling().set(Double.parseDouble(orig("entities"))); forget("entities"); }

            if (on("fpslimit")) {
                remember("maxfps", String.valueOf(o.framerateLimit().get()));
                remember("vsync", String.valueOf(o.enableVsync().get()));
                o.framerateLimit().set(260);
                o.enableVsync().set(false);
            } else if (orig("maxfps") != null) {
                o.framerateLimit().set(Integer.parseInt(orig("maxfps")));
                if (orig("vsync") != null) o.enableVsync().set(Boolean.parseBoolean(orig("vsync")));
                forget("maxfps"); forget("vsync");
            }
            o.save();
        } catch (Throwable ignored) {}
        Store.saveNow();
    }
}
