package de.emregk9.core;

import de.emregk9.Gfx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** HUD als Karte mit Titel und Zeilen "Name ...... Wert". Unterklassen liefern nur die Zeilen. */
public abstract class RowsHud extends HudFeature {
    public record Row(String left, String right, int color) {
        public Row(String left, String right) { this(left, right, 0); }
    }

    private List<Row> cache = new ArrayList<>();
    private static final int PAD = 6, LH = 11;

    protected RowsHud(String id, String name, String desc, boolean on, float x, float y) { super(id, name, desc, on, x, y); }

    protected RowsHud(String id, String name, String desc, Category cat, boolean on, float x, float y) { super(id, name, desc, cat, on, x, y); }

    /** Titel der Karte; null = ohne Titel (kompakt). */
    protected String title() { return name; }

    protected abstract void rows(Minecraft mc, List<Row> out, boolean preview);

    protected int minWidth() { return 70; }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) {
        List<Row> r = new ArrayList<>();
        rows(mc, r, preview);
        cache = r;
        if (r.isEmpty()) return null;
        int w = title() == null ? 0 : tr.width(title()) + 6;
        for (Row row : r) w = Math.max(w, tr.width(row.left()) + (row.right().isEmpty() ? 0 : 12 + tr.width(row.right())));
        w = Math.max(minWidth(), w) + PAD * 2 + 2;
        int h = (title() == null ? 0 : 15) + r.size() * LH + PAD + 3;
        return new int[]{w, h};
    }

    @Override
    protected void paint(GuiGraphicsExtractor ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        int x = PAD + 2, y = 5;
        if (title() != null) { Ui.title(ctx, tr, title(), x, y, w - x - PAD); y += 15; }
        for (Row r : cache) {
            boolean valueOnly = r.right().isEmpty();
            int c = r.color() != 0 ? r.color() : (valueOnly ? Gfx.TEXT : Gfx.MUTED);
            ctx.text(tr, r.left(), x, y, c);
            if (!valueOnly) {
                int vc = r.color() != 0 ? r.color() : Gfx.TEXT;
                ctx.text(tr, r.right(), w - PAD - tr.width(r.right()), y, vc);
            }
            y += LH;
        }
    }
}
