package de.emregk9.streaming;

import de.emregk9.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Gluecksrad fuer das Giveaway: der Gewinner ist vorher fair gelost, das Rad bleibt bei ihm stehen. */
public final class Wheel {
    private record Spin(List<String> names, int win, String prize, Runnable done) {}
    private static final long SPIN = 6500, SHOW = 4000;
    private static final int MAX = 24;
    private static final double TAU = Math.PI * 2;
    private static final ArrayDeque<Spin> QUEUE = new ArrayDeque<>();
    private static Spin cur;
    private static long start;
    private static boolean announced;
    private static int lastSeg;

    private Wheel() {}

    public static boolean busy() { return cur != null || !QUEUE.isEmpty(); }

    public static void clear() { QUEUE.clear(); cur = null; }

    /** Rad mit allen Namen (hoechstens 24, der Gewinner ist immer dabei) einreihen. */
    public static void spin(List<String> pool, String winner, String prize, Random rnd, Runnable done) {
        List<String> l = new ArrayList<>(pool);
        l.remove(winner);
        java.util.Collections.shuffle(l, rnd);
        while (l.size() > MAX - 1) l.remove(l.size() - 1);
        int at = rnd.nextInt(l.size() + 1);
        l.add(at, winner);
        QUEUE.add(new Spin(l, at, prize, done));
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        if (cur == null) {
            cur = QUEUE.poll();
            if (cur == null) return;
            start = now; announced = false; lastSeg = -1;
        }
        if (!announced && now - start >= SPIN) { announced = true; sound(true, 1.2f); cur.done().run(); }
        if (now - start >= SPIN + SHOW) cur = null;
    }

    private static void sound(boolean end, float pitch) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.playSound((end ? SoundEvents.BLOCK_NOTE_BLOCK_BELL : SoundEvents.BLOCK_NOTE_BLOCK_HAT).value(), end ? 1f : 0.6f, pitch);
    }

    private static int color(int i, int n) {
        if (n > 1 && n % 3 == 1 && i == n - 1) return Gfx.lerp(Gfx.ACC1, 0xFF000000, 0.45f);
        return switch (i % 3) {
            case 0 -> Gfx.lerp(Gfx.ACC1, 0xFF000000, 0.12f);
            case 1 -> Gfx.lerp(Gfx.ACC2, 0xFF000000, 0.10f);
            default -> Gfx.lerp(Gfx.lerp(Gfx.ACC1, Gfx.ACC2, 0.5f), 0xFF000000, 0.32f);
        };
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        Spin sp = cur;
        if (sp == null) return;
        Gfx.apply();
        TextRenderer tr = mc.textRenderer;
        int n = sp.names().size();
        double t = Math.min(1.0, (System.currentTimeMillis() - start) / (double) SPIN);
        double seg = TAU / n, pointer = -Math.PI / 2;
        double theta = (pointer - (sp.win() + 0.5) * seg - TAU * 6) * (1 - Math.pow(1 - t, 4));
        boolean stopped = t >= 1.0;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        int r = Math.max(46, Math.min(96, (int) (Math.min(sw, sh) * 0.28))), cx = sw / 2, cy = sh / 2;

        Gfx.box(ctx, cx - r - 16, cy - r - 30, 2 * r + 32, 2 * r + 58, Gfx.alpha(Gfx.BG, 150), Gfx.alpha(Gfx.ACC1, 0x90));
        String head = "Giveaway: " + sp.prize();
        if (tr.getWidth(head) > 2 * r + 20) head = tr.trimToWidth(head, 2 * r + 14) + "…";
        ctx.drawTextWithShadow(tr, head, cx - tr.getWidth(head) / 2, cy - r - 23, Gfx.ACC1);

        // Rad zeilenweise in halben Pixeln, gleiche Farben zusammengefasst
        de.emregk9.C.pose(ctx).pushMatrix();
        de.emregk9.C.pose(ctx).translate(cx, cy);
        de.emregk9.C.pose(ctx).scale(0.5f, 0.5f);
        int rr = r * 2;
        for (int y = -rr; y < rr; y += 2) {
            int half = (int) Math.sqrt(Math.max(0, (double) rr * rr - (y + 1.0) * (y + 1.0)));
            int from = -half, last = 0;
            for (int x = -half; x <= half + 1; x += 2) {
                int col = 0;
                if (x <= half) {
                    double d = Math.sqrt((double) x * x + (double) y * y);
                    if (d > rr - 5) col = Gfx.TEXT;
                    else {
                        double a = ((Math.atan2(y, x) - theta) % TAU + TAU) % TAU;
                        int k = Math.min(n - 1, (int) (a / seg));
                        col = color(k, n);
                        if (stopped && k == sp.win()) col = Gfx.lerp(col, 0xFFFFFFFF, 0.35f + 0.15f * (float) Math.sin(System.currentTimeMillis() / 120.0));
                    }
                }
                if (col != last) { if (last != 0) ctx.fill(from, y, x, y + 2, last); from = x; last = col; }
            }
            if (last != 0) ctx.fill(from, y, half + 1, y + 2, last);
        }
        de.emregk9.C.pose(ctx).popMatrix();

        float ts = n > 16 ? 0.6f : n > 10 ? 0.75f : 0.9f;
        int max = (int) ((r - 24) / ts);
        for (int i = 0; i < n; i++) {
            String name = sp.names().get(i);
            if (tr.getWidth(name) > max) name = tr.trimToWidth(name, max - 6) + "…";
            de.emregk9.C.pose(ctx).pushMatrix();
            de.emregk9.C.pose(ctx).translate(cx, cy);
            de.emregk9.C.pose(ctx).rotate((float) (theta + (i + 0.5) * seg));
            de.emregk9.C.pose(ctx).translate(18, 0);
            de.emregk9.C.pose(ctx).scale(ts, ts);
            ctx.drawTextWithShadow(tr, name, 0, -4, 0xFFFFFFFF);
            de.emregk9.C.pose(ctx).popMatrix();
        }
        Gfx.box(ctx, cx - 10, cy - 10, 20, 20, 0xFF000000 | Gfx.BG, Gfx.TEXT);
        de.emregk9.SkinView.head(ctx, cx - 6, cy - 6, 12);
        for (int k = 0; k < 9; k++) ctx.fill(cx - (9 - k), cy - r - 9 + k, cx + (9 - k), cy - r - 8 + k, 0xFFFFFFFF);

        String foot = stopped ? sp.names().get(sp.win()) + " gewinnt!" : n + " auf dem Rad";
        ctx.drawTextWithShadow(tr, foot, cx - tr.getWidth(foot) / 2, cy + r + 11, stopped ? Gfx.LIVE : Gfx.MUTED);
        int under = (int) ((((pointer - theta) % TAU + TAU) % TAU) / seg);
        if (!stopped && under != lastSeg) { lastSeg = under; sound(false, 1f + (float) t * 0.8f); }
    }
}
