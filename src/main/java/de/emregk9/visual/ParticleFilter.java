package de.emregk9.visual;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Schaltet stoerende Partikel aus (nur fuer dich). */
public class ParticleFilter extends Feature {
    private static ParticleFilter self;

    public ParticleFilter() {
        super("particlefilter", "Partikel ausblenden", "Explosionen, Tränke, Rauch usw. ausblenden.", Category.VISUALS, false);
        self = this;
        bool("explosion", "Explosionen", true);
        bool("effect", "Trank-Effekte", true);
        bool("smoke", "Rauch", false);
        bool("crit", "Krit-Treffer", false);
        bool("totem", "Totem", false);
    }

    public static boolean hide(ParticleOptions e) {
        if (self == null || !self.isOn()) return false;
        Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(e.getType());
        if (id == null) return false;
        String p = id.getPath();
        return (p.startsWith("explosion") && self.b("explosion", true))
            || ((p.equals("effect") || p.equals("entity_effect") || p.equals("instant_effect")) && self.b("effect", true))
            || ((p.endsWith("smoke") || p.equals("poof")) && self.b("smoke", false))
            || ((p.equals("crit") || p.equals("enchanted_hit") || p.equals("damage_indicator")) && self.b("crit", false))
            || (p.equals("totem_of_undying") && self.b("totem", false));
    }
}
