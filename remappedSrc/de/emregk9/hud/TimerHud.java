package de.emregk9.hud;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.HudFeature;
import de.emregk9.core.Ui;
import de.emregk9.tools.Timers;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Laufende Timer (mit Balken) und die Stoppuhr. Erscheint nur, wenn etwas laeuft. */
public class TimerHud extends HudFeature {
    public TimerHud() {
        super("timers", "Timer & Stoppuhr", "Timer: /timer 5m Name · Stoppuhr: /stopwatch", Category.TOOLS, true, 0.42f, 0.10f);
        action("Fenster öffnen", () -> de.emregk9.ui.Screens.open(de.emregk9.ui.TimerScreen::new));
        action("Timer 1 Minute", () -> Timers.add(60, "1 Minute"));
        action("Timer 5 Minuten", () -> Timers.add(300, "5 Minuten"));
        action("Timer 10 Minuten", () -> Timers.add(600, "10 Minuten"));
        action("Timer löschen", Timers::cancelAll);
        action("Stoppuhr Start/Stop", Timers::toggle);
        action("Stoppuhr Runde", Timers::lap);
        action("Stoppuhr Reset", Timers::reset);
    }

    @Override
    public void tick(Minecraft mc) { Timers.tick(); }

    @Override
    public boolean listed() { return false; }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) {
        int n = Timers.timers().size() + (Timers.active() ? 1 : 0);
        if (n == 0 && !preview) return null;
        return new int[]{130, Math.max(1, n) * 20 + 6};
    }

    @Override
    protected void paint(GuiGraphics ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        int y = 5;
        long now = System.currentTimeMillis();
        if (Timers.active() || (preview && Timers.timers().isEmpty())) {
            ctx.drawString(tr, "Stoppuhr", 8, y, Gfx.MUTED);
            String t = Timers.fmtMs(Timers.elapsed());
            ctx.drawString(tr, Component.literal(t).withStyle(s -> s.withBold(true)), w - 6 - tr.width(t) - 1, y, Timers.running() ? Gfx.ACC1 : Gfx.TEXT);
            y += 20;
        }
        List<Timers.Timer> l = Timers.timers();
        for (Timers.Timer t : l) {
            long left = Math.max(0, t.end() - now);
            String name = t.name().length() > 14 ? t.name().substring(0, 13) + "…" : t.name();
            ctx.drawString(tr, name, 8, y, Gfx.MUTED);
            String v = Timers.fmtSec((left + 999) / 1000);
            ctx.drawString(tr, v, w - 6 - tr.width(v), y, left < 10_000 ? Gfx.BAD : Gfx.TEXT);
            Ui.bar(ctx, 8, y + 11, w - 14, 2, t.total() <= 0 ? 0 : left / (float) t.total());
            y += 20;
        }
    }
}
