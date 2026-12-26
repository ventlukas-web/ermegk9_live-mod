package de.emregk9.visual;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.DrawContext;

import java.util.List;

/** Weicher Lichtkreis, der dem Mauszeiger in allen Menues sanft folgt. */
public class CursorGlow extends Feature {
    private float x = -1, y;
    private long last;

    public CursorGlow() {
        super("cursorglow", "Cursor-Licht", "Weicher Lichtkreis um den Mauszeiger in Menüs.", Category.VISUALS, true);
        ints("size", "Größe", 26, List.of(16, 26, 38), List.of("Klein", "Mittel", "Groß"));
        ints("power", "Stärke", 90, List.of(55, 90, 130), List.of("Dezent", "Mittel", "Stark"));
        bool("follow", "Sanft nachziehen", true);
    }

    @Override public boolean listed() { return false; }

    @Override
    public void init() { ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> ScreenEvents.afterRender(screen).register((s, ctx, mx, my, d) -> draw(ctx, mx, my))); }

    private void draw(DrawContext ctx, int mx, int my) {
        if (!isOn() || Gfx.vanilla()) return;
        Gfx.apply();
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f), k = b("follow", true) ? 1 - (float) Math.exp(-dt * 22) : 1;
        if (x < 0 || now - last > 300_000_000L) { x = mx; y = my; } else { x += (mx - x) * k; y += (my - y) * k; }
        last = now;
        Gfx.glow(ctx, x, y, i("size", 26), Gfx.lerp(Gfx.ACC1, Gfx.ACC2, 0.5f), i("power", 90));
    }
}
