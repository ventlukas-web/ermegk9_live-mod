package de.emregk9;

import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Alles, was sich zwischen den Minecraft-Versionen unterscheidet. Diese Datei gehoert zu 1.21.4. */
public final class C {
    private C() {}

    /** Verschieben, Skalieren und Drehen beim Zeichnen. */
    public record Pose(net.minecraft.client.util.math.MatrixStack m) {
        public void pushMatrix() { m.push(); }
        public void popMatrix() { m.pop(); }
        public void translate(float x, float y) { m.translate(x, y, 0f); }
        public void scale(float x, float y) { m.scale(x, y, 1f); }
        public void rotate(float a) { m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(a)); }
    }

    public static Pose pose(DrawContext ctx) { return new Pose(ctx.getMatrices()); }

    public static void hud(Identifier id, Consumer<DrawContext> r) {
        HudLayerRegistrationCallback.EVENT.register(l -> l.attachLayerAfter(IdentifiedLayer.MISC_OVERLAYS, id, (ctx, t) -> r.accept(ctx)));
    }
    private static void replace(Identifier which, BiConsumer<DrawContext, Runnable> r) {
        HudLayerRegistrationCallback.EVENT.register(l -> l.replaceLayer(which, o -> IdentifiedLayer.of(which, (ctx, t) -> r.accept(ctx, () -> o.render(ctx, t)))));
    }
    public static void crosshair(BiConsumer<DrawContext, Runnable> r) { replace(IdentifiedLayer.CROSSHAIR, r); }
    public static void scoreboard(BiConsumer<DrawContext, Runnable> r) { replace(IdentifiedLayer.SCOREBOARD, r); }

    public static String category() { return "key.category.emregk9.main"; }

    public static String name(com.mojang.authlib.GameProfile p) { return p.getName(); }
    public static float tickDelta(MinecraftClient mc) { return mc.getRenderTickCounter().getTickDelta(true); }
    public static ClickEvent suggest(String cmd) { return new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, cmd); }
    public static HoverEvent hover(Text t) { return new HoverEvent(HoverEvent.Action.SHOW_TEXT, t); }
}
