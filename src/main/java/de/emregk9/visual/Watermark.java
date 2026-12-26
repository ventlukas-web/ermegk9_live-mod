package de.emregk9.visual;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.HudFeature;
import de.emregk9.core.Ui;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** "EMREGK9"-Wasserzeichen ingame (verschiebbar) und oben rechts in allen Menues. */
public class Watermark extends HudFeature {
    public Watermark() {
        super("watermark", "Wasserzeichen", "EmreGK9-Schriftzug ingame und in Menüs.", Category.VISUALS, true, 0.005f, 0.005f);
        bool("menus", "In allen Menüs", true);
        bool("ingame", "Ingame anzeigen", false);
        bool("sub", "\"by emregk9_live\" zeigen", true);
    }

    @Override public boolean listed() { return false; }

    @Override protected boolean card() { return false; }

    @Override
    public void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) ->
            de.emregk9.C.after(screen, (ctx, mx, my) -> {
                Screen s = screen;
                if (!isOn() || Gfx.vanilla() || !b("menus", true)) return;
                if (s instanceof de.emregk9.ui.JScreen) return; // eigene Screens haben schon das Logo
                Font tr = client.font;
                String t = "EMREGK9";
                int x = s.width - tr.width(t) - 6, tw = tr.width(t);
                for (var e : s.children())
                    if (e instanceof net.minecraft.client.gui.components.AbstractWidget cw && de.emregk9.C.vis(cw)
                        && cw.getX() < x + tw + 2 && cw.getX() + cw.getWidth() > x - 2 && cw.getY() < 16 && cw.getY() + cw.getHeight() > 3) return;
                Gfx.apply();
                Ui.gradient(ctx, tr, t, x, 5);
            }));
    }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) {
        if (!b("ingame", false) && !preview) return null;
        int w = tr.width("EMREGK9") + 4;
        if (b("sub", true)) w = Math.max(w, tr.width("by emregk9_live") + 4);
        return new int[]{w, b("sub", true) ? 20 : 10};
    }

    @Override
    protected void paint(GuiGraphicsExtractor ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        Ui.gradient(ctx, tr, "EMREGK9", 2, 1);
        if (b("sub", true)) ctx.text(tr, "by emregk9_live", 2, 11, Gfx.alpha(Gfx.MUTED, 0xD0));
    }
}
