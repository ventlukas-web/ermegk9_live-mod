package de.emregk9.hud;

import de.emregk9.Gfx;
import de.emregk9.core.HudFeature;
import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** WASD, Maustasten mit CPS und Leertaste. Gedrueckte Tasten leuchten im Theme-Verlauf. */
public class KeystrokesHud extends HudFeature {
    private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private boolean wasL, wasR;
    private static final int S = 20, G = 2;

    public KeystrokesHud() {
        super("keys", "Keystrokes", "Zeigt WASD, Maustasten (CPS) und Leertaste.", false, 0.01f, 0.72f);
        bool("mouse", "Maustasten + CPS", true);
        bool("space", "Leertaste", true);
    }

    @Override protected boolean card() { return false; }

    @Override
    public void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        if (l && !wasL) left.add(now);
        if (r && !wasR) right.add(now);
        wasL = l; wasR = r;
        while (!left.isEmpty() && now - left.peekFirst() > 1000) left.pollFirst();
        while (!right.isEmpty() && now - right.peekFirst() > 1000) right.pollFirst();
    }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) {
        int h = S * 2 + G;
        if (b("mouse", true)) h += G + 16;
        if (b("space", true)) h += G + 12;
        return new int[]{S * 3 + G * 2, h};
    }

    private static void key(GuiGraphicsExtractor ctx, Font tr, int x, int y, int w, int h, String label, boolean down) {
        if (down) Gfx.roundGrad(ctx, x, y, w, h, Gfx.ACC1, Gfx.ACC2);
        else Gfx.box(ctx, x, y, w, h, Gfx.alpha(0xFF000000 | Gfx.BG, 0xB8), Gfx.LINE);
        ctx.text(tr, label, x + (w - tr.width(label)) / 2, y + (h - 7) / 2, down ? 0xFF1A1016 : Gfx.TEXT, !down);
    }

    @Override
    protected void paint(GuiGraphicsExtractor ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        var o = mc.options;
        key(ctx, tr, S + G, 0, S, S, "W", o.keyUp.isDown());
        key(ctx, tr, 0, S + G, S, S, "A", o.keyLeft.isDown());
        key(ctx, tr, S + G, S + G, S, S, "S", o.keyDown.isDown());
        key(ctx, tr, (S + G) * 2, S + G, S, S, "D", o.keyRight.isDown());
        int y = (S + G) * 2;
        if (b("mouse", true)) {
            int half = (w - G) / 2;
            key(ctx, tr, 0, y, half, 16, "LMB " + left.size(), o.keyAttack.isDown());
            key(ctx, tr, half + G, y, w - half - G, 16, "RMB " + right.size(), o.keyUse.isDown());
            y += 16 + G;
        }
        if (b("space", true)) key(ctx, tr, 0, y, w, 12, "———", o.keyJump.isDown());
    }
}
