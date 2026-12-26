package de.emregk9.hud;

import de.emregk9.core.Notify;
import de.emregk9.core.RowsHud;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Zaehlt, wie viele Totems Spieler in Sichtweite verbraucht haben. */
public class TotemPops extends RowsHud {
    private static TotemPops self;
    private final Map<String, Integer> pops = new LinkedHashMap<>();
    private final Map<String, Long> last = new LinkedHashMap<>();

    public TotemPops() {
        super("pops", "Totem-Pops", "Verbrauchte Totems von dir und Spielern in der Nähe.", false, 0.01f, 0.72f);
        self = this;
        bool("notify", "Hinweis bei jedem Pop", true);
        action("Zurücksetzen", () -> { pops.clear(); last.clear(); });
    }

    @Override public void init() { ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> mc.execute(() -> { pops.clear(); last.clear(); })); }

    /** Vom Mixin: Totem wurde ausgeloest. */
    public static void pop(PlayerEntity p) {
        if (self == null || !self.isOn()) return;
        String n = p.getName().getString();
        int c = self.pops.merge(n, 1, Integer::sum);
        self.last.put(n, System.currentTimeMillis());
        if (self.b("notify", true)) Notify.push("Totem verbraucht", n + " · " + c + "x");
    }

    @Override
    protected void rows(MinecraftClient mc, List<Row> out, boolean preview) {
        if (pops.isEmpty()) { if (preview) out.add(new Row("Spieler", "2")); return; }
        List<String> l = new ArrayList<>(pops.keySet());
        l.sort((a, b) -> Long.compare(last.getOrDefault(b, 0L), last.getOrDefault(a, 0L)));
        for (String n : l.subList(0, Math.min(5, l.size()))) out.add(new Row(n, String.valueOf(pops.get(n))));
    }
}
