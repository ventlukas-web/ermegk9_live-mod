package de.emregk9.ui;

import de.emregk9.Gfx;
import de.emregk9.core.Ui;
import de.emregk9.tools.Timers;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Timer & Stoppuhr: links die Stoppuhr (gross, Runden), rechts Timer (Schnellwahl, eigene Dauer, laufende Timer). */
public class TimerScreen extends JScreen {
    private EditBox dur, name;
    private int px, py, pw, ph, half;

    public TimerScreen(Screen parent) { super("Timer & Stoppuhr", parent); }

    @Override
    protected void build() {
        pw = Math.min(460, width - 20); ph = Math.min(280, height - 16);
        px = (width - pw) / 2; py = (height - ph) / 2; half = (pw - 42) / 2;
        int lx = px + 14, rx = px + 28 + half;
        // Stoppuhr
        int sy = py + 92;
        int bw = (half - 8) / 3;
        button(() -> Timers.running() ? "Stopp" : "Start", Timers::toggle, lx, sy, bw, 18, () -> ACCENT);
        button("Runde", Timers::lap, lx + bw + 4, sy, bw, 18, PLAIN);
        button("Reset", Timers::reset, lx + 2 * (bw + 4), sy, half - 2 * (bw + 4), 18, PLAIN);
        // Timer
        int ty = py + 44, qb = (half - 12) / 4;
        int[] q = {60, 300, 600, 1800};
        String[] ql = {"1 min", "5 min", "10 min", "30 min"};
        for (int i = 0; i < 4; i++) {
            final int sec = q[i]; final String l = ql[i];
            button(l, () -> Timers.add(sec, l), rx + i * (qb + 4), ty, qb, 18, PLAIN);
        }
        dur = field(rx, ty + 24, 52, 18, "", 10, null);
        dur.setHint(Component.literal("2m30s"));
        name = field(rx + 56, ty + 24, half - 56 - 54, 18, "", 40, null);
        name.setHint(Component.literal("Name"));
        button("Start", () -> {
            int s = Timers.parseDuration(dur.getValue());
            if (s > 0) { Timers.add(s, name.getValue()); dur.setValue(""); name.setValue(""); }
        }, rx + half - 50, ty + 24, 50, 18, ACCENT);
        button("Alle Timer löschen", Timers::cancelAll, rx, py + ph - 26, half, 18, PLAIN);
        button("Fertig", this::onClose, lx, py + ph - 26, half, 18, ACCENT);
    }

    @Override
    protected void background(GuiGraphics ctx, int mx, int my) {
        panel(ctx, px, py, pw, ph);
        ctx.fill(px + 21 + half, py + 30, px + 22 + half, py + ph - 32, Gfx.LINE);
    }

    @Override
    protected void foreground(GuiGraphics ctx, int mx, int my, float delta) {
        logo(ctx, px + 14, py + 10);
        ctx.drawString(font, "Timer & Stoppuhr", px + 14 + logoW() + 8, py + 10, Gfx.MUTED, false);
        int lx = px + 14, rx = px + 28 + half;
        ctx.drawString(font, "— STOPPUHR", lx, py + 30, Gfx.MUTED, false);
        ctx.drawString(font, "— TIMER", rx, py + 30, Gfx.MUTED, false);
        // grosse Stoppuhr-Anzeige
        String t = Timers.fmtMs(Timers.elapsed());
        int tw = font.width(Component.literal(t).withStyle(s -> s.withBold(true)));
        float sc = Math.min(3f, (half - 4) / (float) Math.max(1, tw));
        var m = ctx.pose();
        m.pushMatrix();
        m.translate(lx + half / 2f, py + 66);
        m.scale(sc, sc);
        ctx.drawString(font, Component.literal(t).withStyle(s -> s.withBold(true)), -tw / 2, -4, Timers.running() ? Gfx.ACC1 : Gfx.TEXT);
        m.popMatrix();
        // Runden
        List<Long> laps = Timers.laps();
        int y = py + 118, maxY = py + ph - 34;
        for (int i = laps.size() - 1; i >= 0 && y + 10 <= maxY; i--) {
            String l = "Runde " + (i + 1);
            String v = Timers.fmtMs(laps.get(i) - (i > 0 ? laps.get(i - 1) : 0)) + "  (" + Timers.fmtMs(laps.get(i)) + ")";
            ctx.drawString(font, l, lx, y, Gfx.MUTED, false);
            ctx.drawString(font, font.plainSubstrByWidth(v, half - 60), lx + half - font.width(font.plainSubstrByWidth(v, half - 60)), y, Gfx.TEXT, false);
            y += 11;
        }
        // laufende Timer
        long now = System.currentTimeMillis();
        int ty = py + 94;
        List<Timers.Timer> ts = Timers.timers();
        if (ts.isEmpty()) ctx.drawString(font, "Kein Timer aktiv.", rx, ty, Gfx.MUTED, false);
        for (Timers.Timer tm : ts) {
            if (ty + 18 > maxY) break;
            long left = Math.max(0, tm.end() - now);
            String v = Timers.fmtSec((left + 999) / 1000);
            ctx.drawString(font, font.plainSubstrByWidth(tm.name(), half - font.width(v) - 8), rx, ty, Gfx.TEXT, false);
            ctx.drawString(font, v, rx + half - font.width(v), ty, left < 10_000 ? Gfx.BAD : Gfx.ACC2, false);
            Ui.bar(ctx, rx, ty + 10, half, 2, tm.total() <= 0 ? 0 : left / (float) tm.total());
            ty += 18;
        }
    }
}
