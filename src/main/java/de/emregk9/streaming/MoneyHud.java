package de.emregk9.streaming;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Notify;
import de.emregk9.core.RowsHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Spenden im Stream: Hinweis mit Ton bei Zahlungen an dich, Summe der Sitzung und beste Spender. */
public class MoneyHud extends RowsHud {
    private final Map<String, Long> by = new LinkedHashMap<>();
    private long total;

    public MoneyHud() {
        super("donations", "Spenden & Top-Spender", "Alarm bei /pay an dich, Summe und Rangliste.", Category.STREAM, false, 0.80f, 0.10f);
        bool("alert", "Hinweis zeigen", true);
        bool("sound", "Ton", true);
        text("min", "Hinweis ab Betrag (z. B. 100k)", "0");
        ints("top", "Ränge", 3, List.of(1, 3, 5), List.of("1", "3", "5"));
        action("Zurücksetzen", () -> { by.clear(); total = 0; });
    }

    @Override public void init() { Payments.listen((p, a) -> MinecraftClient.getInstance().execute(() -> paid(p, a))); }

    private void paid(String player, long amount) {
        if (!isOn()) return;
        total += amount;
        by.merge(player, amount, Long::sum);
        if (amount < Math.max(0, Payments.parseAmount(s("min", "0")))) return;
        if (b("alert", true)) Notify.push("Spende: $" + Payments.fmt(amount), "von " + player, Gfx.ACC1);
        MinecraftClient mc = MinecraftClient.getInstance();
        if (b("sound", true) && mc.player != null) mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.2f);
    }

    @Override protected String title() { return "Top-Spender"; }

    @Override
    protected void rows(MinecraftClient mc, List<Row> out, boolean preview) {
        List<Map.Entry<String, Long>> l = new ArrayList<>(by.entrySet());
        l.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        for (int k = 0; k < Math.min(i("top", 3), l.size()); k++)
            out.add(new Row((k + 1) + ". " + l.get(k).getKey(), "$" + Payments.fmt(l.get(k).getValue()), k == 0 ? Gfx.ACC1 : 0));
        if (l.isEmpty() && preview) out.add(new Row("1. Spieler", "$100k", Gfx.ACC1));
        if (!out.isEmpty()) out.add(new Row("Gesamt", "$" + Payments.fmt(total)));
    }
}
