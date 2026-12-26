package de.emregk9;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * EmreGK9-Design: Verlauf aus zwei Theme-Farben auf dunklem Grund (Standard "Gold & Rosa": Gold -> Hellrosa),
 * kantige Karten (kleiner Radius), Verlaufs-Leiste links, eckige Schalter.
 */
public final class Gfx {
    // Farben des aktiven Themes (werden pro Frame aus EmreTheme gesetzt)
    public static int ACC1 = 0xFFFFCF5C;
    public static int ACC2 = 0xFFFFB8DE;
    public static int BG = 0x1A1016;               // RGB, Alpha kommt von der Einstellung
    public static int PANEL = 0xF21A1016;
    public static int TILE = 0xFF241A20;
    public static int TILE_HOVER = 0xFF30232B;
    public static int OFF = 0xFF3A2E35;
    public static final int LINE = 0x0EFFFFFF;
    public static int TEXT = 0xFFFFF0F6;
    public static int MUTED = 0xFFB89AA8;
    private static EmreTheme applied;
    public static final int LIVE = 0xFF3EE08F;
    public static final int WAIT = 0xFFFFC94D;
    public static final int BAD = 0xFFFF5A5A;

    private Gfx() {}

    /** Aktives Theme uebernehmen (billig, nur bei Wechsel wird gerechnet). */
    public static void apply() {
        EmreTheme t = EmreTheme.current();
        if (t.equals(applied)) return;
        applied = t;
        ACC1 = t.acc1(); ACC2 = t.acc2();
        BG = t.bg() & 0xFFFFFF;
        PANEL = 0xF2000000 | BG;
        TILE = lerp(0xFF000000 | BG, 0xFFFFFFFF, 0.06f);
        TILE_HOVER = lerp(0xFF000000 | BG, 0xFFFFFFFF, 0.12f);
        OFF = lerp(0xFF000000 | BG, 0xFFFFFFFF, 0.16f);
        TEXT = t.text(); MUTED = t.muted();
    }

    /** Kacheln durchsichtig (a < 255) oder wieder deckend (255) zeichnen. */
    public static void glass(int a) {
        TILE = alpha(TILE, a); TILE_HOVER = alpha(TILE_HOVER, Math.min(255, a + 40)); OFF = alpha(OFF, Math.min(255, a + 60));
    }

    /** Kennung, damit gecachte Chat-Zeilen beim Theme-Wechsel neu gebaut werden. */
    public static int themeKey() { return applied == null ? 0 : applied.hashCode(); }

    public static boolean vanilla() { return EmreConfig.get().vanilla; }

    /** Knopf wie im normalen Minecraft: graue Flaeche, helle Kante oben, dunkle unten, weisser Rand bei Hover. */
    public static void vanillaButton(GuiGraphicsExtractor c, int x, int y, int w, int h, boolean hover, boolean active) {
        c.fill(x, y, x + w, y + h, hover ? 0xFFFFFFFF : 0xFF000000);
        c.fill(x + 1, y + 1, x + w - 1, y + h - 1, active ? 0xFF6F6F6F : 0xFF2C2C2C);
        if (!active) return;
        c.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFFAAAAAA);
        c.fill(x + 1, y + 1, x + 2, y + h - 1, 0xFFAAAAAA);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, 0xFF565656);
    }

    /** Eckenradius aus den Design-Einstellungen (0 = eckig). */
    public static int R() {
        if (vanilla()) return 0;
        try { return Math.max(0, Math.min(16, EmreConfig.get().radius)); } catch (Throwable t) { return 4; }
    }

    /** Ab hier in halben Pixeln zeichnen: Rundungen werden doppelt so fein. Danach popMatrix(). */
    private static void half(GuiGraphicsExtractor c) {
        c.pose().pushMatrix();
        c.pose().scale(0.5f, 0.5f);
    }

    private static int clampR(int r, int w, int h) { return Math.max(0, Math.min(r, Math.min(w, h) / 2)); }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = a >>> 24, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = b >>> 24, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
            | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static int alpha(int col, int a) {
        return (Math.max(0, Math.min(255, a)) << 24) | (col & 0xFFFFFF);
    }

    private static int inset(int r, int i) {
        double dy = r - i - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    /** Rechteck mit kleinem Radius, ohne Ueberlappung (gleichmaessige Transparenz). */
    public static void round(GuiGraphicsExtractor c, int x, int y, int w, int h, int r, int col) {
        roundFixed(c, x, y, w, h, clampR(R(), w, h), col);   // Radius kommt aus der Einstellung "Ecken"
    }

    /** Waagrechter Verlauf (Spalte fuer Spalte). */
    public static void hgrad(GuiGraphicsExtractor c, int x1, int y1, int x2, int y2, int left, int right) {
        int w = Math.max(1, x2 - x1);
        int step = Math.max(1, w / 48); // hoechstens ~48 Fuellungen pro Verlauf
        for (int i = 0; i < w; i += step) {
            c.fill(x1 + i, y1, x1 + Math.min(w, i + step), y2, lerp(left, right, w <= 1 ? 0 : i / (float) (w - 1)));
        }
    }

    /** Senkrechter Verlauf. */
    public static void vgrad(GuiGraphicsExtractor c, int x1, int y1, int x2, int y2, int top, int bottom) {
        c.fillGradient(x1, y1, x2, y2, top, bottom);
    }

    /** Rahmen, folgt dem eingestellten Eckenradius. */
    public static void outline(GuiGraphicsExtractor c, int x, int y, int w, int h, int col) {
        half(c);
        int X = x * 2, Y = y * 2, W = w * 2, H = h * 2, r = clampR(R(), w, h) * 2;
        c.fill(X + r, Y, X + W - r, Y + 1, col);
        c.fill(X + r, Y + H - 1, X + W - r, Y + H, col);
        c.fill(X, Y + r, X + 1, Y + H - r, col);
        c.fill(X + W - 1, Y + r, X + W, Y + H - r, col);
        for (int i = 0; i < r; i++) {
            int a = inset(r, i), b = Math.max(a + 1, i == 0 ? r : inset(r, i - 1));
            c.fill(X + a, Y + i, X + b, Y + i + 1, col);
            c.fill(X + W - b, Y + i, X + W - a, Y + i + 1, col);
            c.fill(X + a, Y + H - 1 - i, X + b, Y + H - i, col);
            c.fill(X + W - b, Y + H - 1 - i, X + W - a, Y + H - i, col);
        }
        c.pose().popMatrix();
    }

    /** Waagrechter Verlauf mit abgerundeten Ecken (z. B. Akzent-Knoepfe). */
    public static void roundGrad(GuiGraphicsExtractor c, int x, int y, int w, int h, int left, int right) {
        roundGradFixed(c, x, y, w, h, clampR(R(), w, h), left, right);
    }

    private static void roundFixed(GuiGraphicsExtractor c, int x, int y, int w, int h, int r, int col) {
        r = clampR(r, w, h);
        if (h > 2 * r) c.fill(x, y + r, x + w, y + h - r, col);
        if (r == 0) return;
        half(c);
        int X = x * 2, Y = y * 2, W = w * 2, H = h * 2, R = r * 2;
        for (int i = 0; i < R; i++) {
            int in = inset(R, i);
            c.fill(X + in, Y + i, X + W - in, Y + i + 1, col);
            c.fill(X + in, Y + H - 1 - i, X + W - in, Y + H - i, col);
        }
        c.pose().popMatrix();
    }

    private static void roundGradFixed(GuiGraphicsExtractor c, int x, int y, int w, int h, int r, int left, int right) {
        r = clampR(r, w, h);
        half(c);
        int X = x * 2, Y = y * 2, W = w * 2, H = h * 2, R = r * 2, mid = Math.max(1, (W - 2 * R) / 40);
        for (int i = 0; i < W; ) {                       // Spalten: am Rand fein, in der Mitte breit
            int edge = Math.min(i, W - 1 - i);
            int step = edge < R || W - i <= R ? 1 : Math.max(1, Math.min(mid, W - R - i));
            int in = edge < R ? inset(R, edge) : 0;
            c.fill(X + i, Y + in, X + i + step, Y + H - in, lerp(left, right, i / (float) Math.max(1, W - 1)));
            i += step;
        }
        c.pose().popMatrix();
    }

    /** Gefuellte Flaeche + Rahmen, beides mit dem eingestellten Radius. */
    public static void box(GuiGraphicsExtractor c, int x, int y, int w, int h, int fill, int border) {
        round(c, x, y, w, h, 0, fill);
        if (border != 0) outline(c, x, y, w, h, border);
    }

    /** Frueher eine Akzentleiste am Rand; bewusst leer, damit alles ruhig und sauber aussieht. */
    public static void sideBar(GuiGraphicsExtractor c, int x, int y, int h, int top, int bottom) {}

    private static final java.util.Map<Integer, int[]> GLOW = new java.util.HashMap<>();

    /** Weicher Lichtkreis ohne sichtbare Ringe: die Deckkraft faellt in 1/255-Schritten nach aussen ab. */
    public static void glow(GuiGraphicsExtractor c, float cx, float cy, int r, int col, int strength) {
        int[] runs = GLOW.computeIfAbsent(r * 256 + strength, k -> {
            java.util.ArrayList<Integer> l = new java.util.ArrayList<>();
            int step = r > 40 ? 2 : 1;
            for (int y = -r; y < r; y += step) {
                int from = -r, last = 0;
                for (int x = -r; x <= r; x += step) {
                    double d = Math.min(1, Math.hypot(x + step / 2.0, y + step / 2.0) / r), f = 1 - d;
                    int a = x >= r ? 0 : (int) Math.round(strength * f * f * (3 - 2 * f));
                    if (a != last) {
                        if (last > 0) { l.add(from); l.add(y); l.add(x); l.add(y + step); l.add(last); }
                        from = x; last = a;
                    }
                }
            }
            return l.stream().mapToInt(Integer::intValue).toArray();
        });
        c.pose().pushMatrix();
        c.pose().translate(cx, cy);
        for (int i = 0; i < runs.length; i += 5) c.fill(runs[i], runs[i + 1], runs[i + 2], runs[i + 3], alpha(col, runs[i + 4]));
        c.pose().popMatrix();
    }

    /** Eckiger Schalter im Sunset-Look (16 x 8). */
    public static void toggle(GuiGraphicsExtractor c, int x, int y, boolean on) {
        if (R() >= 3) {
            // Pille mit runden Enden und rundem Knopf
            if (on) roundGradFixed(c, x, y, 16, 8, 4, ACC1, ACC2); else roundFixed(c, x, y, 16, 8, 4, OFF);
            roundFixed(c, on ? x + 9 : x + 1, y + 1, 6, 6, 3, on ? TEXT : MUTED);
            return;
        }
        if (on) {
            hgrad(c, x, y, x + 16, y + 8, ACC1, ACC2);
            c.fill(x + 9, y + 1, x + 15, y + 7, TEXT);
        } else {
            c.fill(x, y, x + 16, y + 8, OFF);
            c.fill(x + 1, y + 1, x + 7, y + 7, MUTED);
        }
    }
}
