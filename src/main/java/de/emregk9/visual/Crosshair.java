package de.emregk9.visual;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.List;

/** Eigenes Fadenkreuz: Form, Farbe, Groesse, Abstand, Dicke, Punkt, Kontur. */
public class Crosshair extends Feature {
    private static final int[] RGB = {0, 0xFFFFFFFF, 0xFFFFCF5C, 0xFFFFB8DE, 0xFF4ADE80, 0xFFEF4444, 0xFF22D3EE};

    public Crosshair() {
        super("crosshair", "Eigenes Fadenkreuz", "Form, Farbe und Größe selbst wählen.", Category.VISUALS, false);
        ints("style", "Form", 0, List.of(0, 1, 2, 3), List.of("Plus", "T-Form", "Kreis", "Nur Punkt"));
        ints("color", "Farbe", 0, List.of(0, 1, 2, 3, 4, 5, 6), List.of("Theme", "Weiß", "Gold", "Hellrosa", "Grün", "Rot", "Cyan"));
        ints("len", "Länge", 5, List.of(3, 4, 5, 6, 8, 10), List.of("3", "4", "5", "6", "8", "10"));
        ints("gap", "Abstand", 2, List.of(0, 1, 2, 3, 4, 6), List.of("0", "1", "2", "3", "4", "6"));
        ints("thick", "Dicke", 1, List.of(1, 2, 3), List.of("1", "2", "3"));
        bool("dot", "Punkt in der Mitte", false);
        bool("outline", "Schwarze Kontur", true);
    }

    @Override
    public void init() {
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, orig -> (ctx, tick) -> {
            if (!isOn()) { orig.render(ctx, tick); return; }
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden || !mc.options.getPerspective().isFirstPerson()) return;
            Gfx.apply();
            draw(ctx, ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2);
        });
    }

    private void draw(DrawContext ctx, int cx, int cy) {
        int style = i("style", 0), len = i("len", 5), gap = i("gap", 2), t = i("thick", 1), half = t / 2;
        int ci = i("color", 0), col = ci == 0 ? Gfx.lerp(Gfx.ACC1, Gfx.ACC2, 0.5f) : RGB[Math.floorMod(ci, RGB.length)];
        for (int pass = b("outline", true) ? 0 : 1; pass < 2; pass++) {
            int e = pass == 0 ? 1 : 0, c = pass == 0 ? 0xFF000000 : col;
            if (style == 2) {
                int r = gap + len / 2 + 2;
                for (int a = 0; a < 48; a++) {
                    double ang = a * Math.PI / 24;
                    int px = cx + (int) Math.round(Math.cos(ang) * r), py = cy + (int) Math.round(Math.sin(ang) * r);
                    ctx.fill(px - half - e, py - half - e, px - half + t + e, py - half + t + e, c);
                }
            } else if (style != 3) {
                ctx.fill(cx - gap - len - e, cy - half - e, cx - gap + e, cy - half + t + e, c);
                ctx.fill(cx + gap + 1 - e, cy - half - e, cx + gap + 1 + len + e, cy - half + t + e, c);
                ctx.fill(cx - half - e, cy + gap + 1 - e, cx - half + t + e, cy + gap + 1 + len + e, c);
                if (style == 0) ctx.fill(cx - half - e, cy - gap - len - e, cx - half + t + e, cy - gap + e, c);
            }
            if (style == 3 || b("dot", false)) {
                int d = style == 3 ? t + 1 : t;
                ctx.fill(cx - d / 2 - e, cy - d / 2 - e, cx - d / 2 + d + e, cy - d / 2 + d + e, c);
            }
        }
    }
}
