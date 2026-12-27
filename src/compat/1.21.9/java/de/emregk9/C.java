package de.emregk9;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Alles, was sich zwischen den Minecraft-Versionen unterscheidet. Diese Datei gehoert zu 1.21.9 bis 1.21.11. */
public final class C {
    private C() {}

    /** Verschieben, Skalieren und Drehen beim Zeichnen. */
    public record Pose(org.joml.Matrix3x2fStack m) {
        public void pushMatrix() { m.pushMatrix(); }
        public void popMatrix() { m.popMatrix(); }
        public void translate(float x, float y) { m.translate(x, y); }
        public void scale(float x, float y) { m.scale(x, y); }
        public void rotate(float a) { m.rotate(a); }
    }

    public static Pose pose(DrawContext ctx) { return new Pose(ctx.getMatrices()); }

    public static void hud(Identifier id, Consumer<DrawContext> r) { HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, id, (ctx, t) -> r.accept(ctx)); }
    public static void crosshair(BiConsumer<DrawContext, Runnable> r) { HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, o -> (ctx, t) -> r.accept(ctx, () -> o.render(ctx, t))); }
    public static void scoreboard(BiConsumer<DrawContext, Runnable> r) { HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, o -> (ctx, t) -> r.accept(ctx, () -> o.render(ctx, t))); }

    private static net.minecraft.client.option.KeyBinding.Category cat;
    public static net.minecraft.client.option.KeyBinding.Category category() {
        if (cat == null) cat = net.minecraft.client.option.KeyBinding.Category.create(Identifier.of("emregk9", "main"));
        return cat;
    }

    public static String name(com.mojang.authlib.GameProfile p) { return p.name(); }
    public static float tickDelta(MinecraftClient mc) { return mc.getRenderTickCounter().getTickProgress(true); }
    public static ClickEvent suggest(String cmd) { return new ClickEvent.SuggestCommand(cmd); }
    public static HoverEvent hover(Text t) { return new HoverEvent.ShowText(t); }
}
