package de.emregk9.hud;

import de.emregk9.Gfx;
import de.emregk9.core.HudFeature;
import de.emregk9.core.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class RamHud extends HudFeature {
    public RamHud() {
        super("ram", "RAM", "Belegter Arbeitsspeicher von Minecraft.", false, 0.01f, 0.58f);
    }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) { return new int[]{110, 24}; }

    @Override
    protected void paint(GuiGraphicsExtractor ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) >> 20, max = rt.maxMemory() >> 20;
        float f = max <= 0 ? 0 : used / (float) max;
        ctx.text(tr, "RAM", 8, 4, Gfx.MUTED);
        String v = used + " / " + max + " MB";
        ctx.text(tr, v, w - 6 - tr.width(v), 4, f > 0.9f ? Gfx.BAD : Gfx.TEXT);
        Ui.bar(ctx, 8, 16, w - 14, 3, f);
    }
}
