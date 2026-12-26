package de.emregk9.core;

import de.emregk9.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Zeichen-Bausteine im EmreGK9-Design (kantige Karten, Verlaufs-Leiste, Theme-Farben). */
public final class Ui {
    private Ui() {}

    /** HUD-Karte: dunkler Grund (Deckkraft aus HUD-Einstellung), Verlaufs-Leiste links, feiner Rand. */
    public static void card(GuiGraphicsExtractor ctx, int x, int y, int w, int h) {
        Gfx.apply();
        int a = Math.round(Store.integer("hud", "bg", 65) * 2.55f);
        Gfx.round(ctx, x, y, w, h, 0, (a << 24) | Gfx.BG);
        Gfx.sideBar(ctx, x, y, h, Gfx.ACC1, Gfx.ACC2);
    }

    /** Ueberschrift einer Karte: Theme-Farbe, fett, mit feiner Verlaufslinie darunter. */
    public static void title(GuiGraphicsExtractor ctx, Font tr, String t, int x, int y, int w) {
        ctx.text(tr, Component.literal(t).withStyle(s -> s.withBold(true)), x, y, Gfx.ACC1);
    }

    /** Text mit Farbverlauf (Theme-Farbe 1 -> 2). */
    public static int gradient(GuiGraphicsExtractor ctx, Font tr, String s, int x, int y) {
        int cx = x, n = Math.max(1, s.length() - 1);
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            ctx.text(tr, ch, cx, y, Gfx.lerp(Gfx.ACC1, Gfx.ACC2, (float) i / n));
            cx += tr.width(ch);
        }
        return cx - x;
    }

    /** Kleiner Status-Chip (z. B. LIVE). */
    public static int chip(GuiGraphicsExtractor ctx, Font tr, String s, int x, int y, int col) {
        int w = tr.width(s) + 8;
        Gfx.round(ctx, x, y, w, 11, 0, Gfx.alpha(col, 0x40));
        if (Gfx.R() < 3) ctx.fill(x, y, x + 1, y + 11, col);
        ctx.text(tr, s, x + 5, y + 2, col, false);
        return w;
    }

    /** Kachel-Button im Menue-Look. accent = Verlauf; hover = hellerer Grund + Theme-Rand. */
    public static void tile(GuiGraphicsExtractor ctx, int x, int y, int w, int h, boolean hover, boolean accent) {
        if (Gfx.vanilla()) { Gfx.vanillaButton(ctx, x, y, w, h, hover || accent, true); return; }
        if (accent) {
            Gfx.roundGrad(ctx, x, y, w, h, hover ? Gfx.lerp(Gfx.ACC1, 0xFFFFFFFF, 0.15f) : Gfx.ACC1, Gfx.ACC2);
            return;
        }
        Gfx.box(ctx, x, y, w, h, hover ? Gfx.TILE_HOVER : Gfx.TILE, hover ? Gfx.alpha(Gfx.ACC1, 0x70) : 0);
    }

    /** Waagrechter Fortschrittsbalken 0..1 im Verlauf. */
    public static void bar(GuiGraphicsExtractor ctx, int x, int y, int w, int h, float f) {
        Gfx.round(ctx, x, y, w, h, 0, 0x30FFFFFF);
        int fw = Math.round(w * Math.max(0, Math.min(1, f)));
        if (fw > 0) Gfx.roundGrad(ctx, x, y, fw, h, Gfx.ACC1, Gfx.ACC2);
    }
}
