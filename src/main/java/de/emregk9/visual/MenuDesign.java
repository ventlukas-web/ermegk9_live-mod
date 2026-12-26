package de.emregk9.visual;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.core.Store;
import de.emregk9.core.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

/**
 * Emre-Design fuer Minecraft selbst: Buttons und Slider, Menue-Hintergruende, Hauptmenue-Hintergrund und Ladebildschirm.
 * Die Mixins fragen hier nach, ob etwas umgestylt werden soll, und lassen hier zeichnen.
 */
public class MenuDesign extends Feature {
    private static MenuDesign self;

    public MenuDesign() {
        super("menudesign", "Menü-Design", "Minecraft-Buttons, Menüs, Hauptmenü und Ladebildschirm im Emre-Design.", Category.VISUALS, true);
        self = this;
        bool("buttons", "Buttons & Slider", true);
        bool("backgrounds", "Menü-Hintergründe", true);
        bool("title", "Hauptmenü-Hintergrund", true);
        bool("splash", "Ladebildschirm", true);
    }

    @Override public boolean listed() { return false; }

    private static boolean on(String key) {
        try { return self != null && !Gfx.vanilla() && self.isOn() && Store.bool(self.id, key, true); } catch (Throwable t) { return false; }
    }

    /** Knoepfe, die JoinButton selbst zeichnet. */
    public static final java.util.Set<Object> OWN = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public static boolean buttons() { return on("buttons"); }
    public static boolean backgrounds() { return on("backgrounds"); }
    public static boolean title() { return on("title"); }
    public static boolean splash() { return on("splash"); }

    // ---------------------------------------------------------------- Buttons

    public static void button(DrawContext ctx, ClickableWidget w, int mx, int my) {
        if (!w.visible) return;
        Gfx.apply();
        MinecraftClient mc = MinecraftClient.getInstance();
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        boolean hover = w.active && (w.isHovered() || w.isFocused());
        if (!w.active) Gfx.box(ctx, x, y, bw, bh, Gfx.alpha(0xFF000000 | Gfx.BG, 0xC0), Gfx.LINE);
        else Ui.tile(ctx, x, y, bw, bh, hover, false);
        label(ctx, mc.textRenderer, w.getMessage(), x, y, bw, bh, w.active ? Gfx.TEXT : Gfx.alpha(Gfx.MUTED, 0xA0));
    }

    public static void slider(DrawContext ctx, ClickableWidget w, double value, int mx, int my) {
        if (!w.visible) return;
        Gfx.apply();
        MinecraftClient mc = MinecraftClient.getInstance();
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        boolean hover = w.active && (w.isHovered() || w.isFocused());
        Gfx.box(ctx, x, y, bw, bh, hover ? Gfx.TILE_HOVER : Gfx.TILE, hover ? Gfx.ACC1 : Gfx.LINE);
        double v = Math.max(0, Math.min(1, value));
        int fill = (int) Math.round((bw - 2) * v);
        if (fill > 2) Gfx.roundGrad(ctx, x + 1, y + 1, fill, bh - 2, Gfx.alpha(Gfx.ACC1, 0x90), Gfx.alpha(Gfx.ACC2, 0x90));
        int hx = x + 1 + Math.max(0, Math.min(bw - 8, fill - 3));
        Gfx.round(ctx, hx, y + 2, 6, bh - 4, 0, hover ? 0xFFFFFFFF : Gfx.TEXT);
        label(ctx, mc.textRenderer, w.getMessage(), x, y, bw, bh, w.active ? Gfx.TEXT : Gfx.MUTED);
    }

    private static void label(DrawContext ctx, TextRenderer tr, Text msg, int x, int y, int w, int h, int col) {
        String s = msg.getString();
        if (tr.getWidth(msg) > w - 8) {
            s = tr.trimToWidth(s, w - 14) + "…";
            ctx.drawTextWithShadow(tr, s, x + (w - tr.getWidth(s)) / 2, y + (h - 8) / 2, col);
        } else ctx.drawTextWithShadow(tr, msg, x + (w - tr.getWidth(msg)) / 2, y + (h - 8) / 2, col);
    }

    // ---------------------------------------------------------------- Hintergruende

    /** Ruhiger Emre-Hintergrund mit langsam treibenden, weichen Lichtflecken. alpha < 255 = ueber der Welt. */
    public static void background(DrawContext ctx, int w, int h, int alpha) {
        Gfx.apply();
        int bg = 0xFF000000 | Gfx.BG;
        int top = Gfx.lerp(bg, Gfx.ACC1, 0.10f), bottom = Gfx.lerp(bg, Gfx.ACC2, 0.16f);
        ctx.fillGradient(0, 0, w, h, Gfx.alpha(top, alpha), Gfx.alpha(bottom, alpha));
        if (alpha < 200) return; // ueber der Welt nur getoent
        double t = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 3; i++) {
            double px = (0.15 + 0.7 * hash(i)) * w + Math.sin(t * 0.07 + i * 1.7) * w * 0.08;
            double py = (0.15 + 0.7 * hash(i + 20)) * h + Math.cos(t * 0.05 + i * 2.3) * h * 0.08;
            Gfx.glow(ctx, (float) px, (float) py, (int) (Math.min(w, h) * (0.35 + 0.12 * hash(i + 40))), Gfx.lerp(Gfx.ACC1, Gfx.ACC2, (float) hash(i + 60)), 26);
        }
        // wenige feine Punkte
        for (int i = 0; i < 36; i++) {
            int px = (int) (hash(i + 1000) * w + Math.sin(t * 0.4 + i) * 3), py = (int) ((hash(i + 2000) * h - t * (4 + 10 * hash(i + 3000))) % h);
            if (py < 0) py += h;
            int col = Gfx.lerp(Gfx.ACC1, Gfx.ACC2, (float) hash(i + 4000));
            if (i % 5 == 0) { // groessere, leuchtende Punkte
                int a = (int) (90 + 70 * Math.sin(t * 1.3 + i));
                ctx.fill(px - 2, py - 1, px + 3, py + 2, Gfx.alpha(col, 30));
                ctx.fill(px - 1, py - 2, px + 2, py + 3, Gfx.alpha(col, 30));
                ctx.fill(px, py, px + 2, py + 2, Gfx.alpha(col, a));
            } else ctx.fill(px, py, px + 1, py + 1, Gfx.alpha(col, 70 + (int) (60 * hash(i + 5000))));
        }
        // Vignette
        int v = Math.max(20, h / 5);
        ctx.fillGradient(0, 0, w, v, 0x66000000, 0x00000000);
        ctx.fillGradient(0, h - v, w, h, 0x00000000, 0x77000000);
    }

    private static double hash(int i) { long x = i * 2654435761L; x ^= x >>> 13; return (x & 0xFFFF) / 65535.0; }

    // ---------------------------------------------------------------- Ladebildschirm

    private static final String[] LOGO = {
        "#####  #   #  ####   #####   ####  #   #   ### ",
        "#      ## ##  #   #  #      #      #  #   #   #",
        "#      # # #  #   #  #      #      # #    #   #",
        "####   # # #  ####   ####   #  ##  ##      ####",
        "#      #   #  # #    #      #   #  # #        #",
        "#      #   #  #  #   #      #   #  #  #   #   #",
        "#####  #   #  #   #  #####   ####  #   #   ### "};

    /** Ladebildschirm: Hintergrund, grosses Logo, Fortschritt. alpha fuer das Ausblenden am Ende. */
    public static void splash(DrawContext ctx, int w, int h, float progress, float alpha) {
        if (alpha <= 0.01f) return;
        Gfx.apply();
        int a = (int) (255 * Math.max(0, Math.min(1, alpha)));
        int bg = 0xFF000000 | Gfx.BG;
        ctx.fillGradient(0, 0, w, h, Gfx.alpha(Gfx.lerp(bg, Gfx.ACC1, 0.08f), a), Gfx.alpha(Gfx.lerp(bg, Gfx.ACC2, 0.14f), a));
        if (a < 30) return;
        // Logo aus Kaestchen statt Schrift: die Schrift ist hier noch nicht geladen
        int cols = LOGO[0].length(), px = Math.max(2, Math.min(8, w * 55 / 100 / cols)), tw = cols * px;
        int lx = (w - tw) / 2, ly = h / 2 - 4 * px - 14;
        for (int y = 0; y < LOGO.length; y++) for (int x = 0; x < cols; ) {
            if (LOGO[y].charAt(x) != '#') { x++; continue; }
            ctx.fill(lx + x * px, ly + y * px, lx + (x + 1) * px, ly + (y + 1) * px, Gfx.alpha(Gfx.lerp(Gfx.ACC1, Gfx.ACC2, x / (float) cols), a));
            x++;
        }
        int bw = tw, bx = lx, by = ly + 8 * px + 12;
        Gfx.round(ctx, bx, by, bw, 6, 0, Gfx.alpha(0xFFFFFFFF, Math.min(a, 0x22)));
        int fw = Math.round(bw * Math.max(0, Math.min(1, progress)));
        if (fw > 2) Gfx.roundGrad(ctx, bx, by, fw, 6, Gfx.alpha(Gfx.ACC1, a), Gfx.alpha(Gfx.ACC2, a));
    }
}
