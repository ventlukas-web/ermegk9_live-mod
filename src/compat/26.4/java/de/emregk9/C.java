package de.emregk9;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Alles, was sich zwischen den Minecraft-Versionen unterscheidet. Diese Datei gehoert zu 26.4. */
public final class C {
    public static final int NONE = InputConstants.UNKNOWN.getValue(), KEY_J = InputConstants.KEY_J, KEY_H = InputConstants.KEY_H, KEY_C = InputConstants.KEY_C,
        KEY_F9 = InputConstants.KEY_F9, KEY_ESC = InputConstants.KEY_ESCAPE, KEY_ENTER = InputConstants.KEY_RETURN;

    private C() {}

    public interface Draw { void draw(GuiGraphicsExtractor ctx, int mx, int my); }

    // ---- Screens
    public static Screen screen(Minecraft mc) { return mc.gui.screen(); }
    public static void setScreen(Screen s) { Minecraft.getInstance().gui.setScreen(s); }
    public static void before(Screen s, Runnable r) { ScreenEvents.beforeExtract(s).register((a, b) -> r.run()); }
    public static void after(Screen s, Draw r) { ScreenEvents.afterExtract(s).register((a, ctx) -> r.draw(ctx, ctx.mouseX(), ctx.mouseY())); }

    /** Grundlage aller eigenen Screens. */
    public abstract static class Base extends Screen {
        protected Base(Component t) { super(t); }
        protected abstract void drawBack(GuiGraphicsExtractor ctx, int mx, int my, float d);
        protected abstract void drawFront(GuiGraphicsExtractor ctx, int mx, int my, float d);
        @Override public void extractBackground(GuiGraphicsExtractor ctx) { drawBack(ctx, ctx.mouseX(), ctx.mouseY(), 0f); }
        @Override public void extractRenderState(GuiGraphicsExtractor ctx) { super.extractRenderState(ctx); drawFront(ctx, ctx.mouseX(), ctx.mouseY(), 0f); }
    }

    // ---- HUD
    public static void hudAfter(Identifier after, Identifier id, Consumer<GuiGraphicsExtractor> r) { HudElementRegistry.attachElementAfter(after, id, ctx -> r.accept(ctx)); }
    public static void hudReplace(Identifier id, BiConsumer<GuiGraphicsExtractor, Runnable> r) {
        HudElementRegistry.replaceElement(id, orig -> ctx -> r.accept(ctx, () -> orig.extractRenderState(ctx)));
    }
    public static boolean hudHidden(Minecraft mc) { return mc.gui.hud.isHidden(); }
    public static void hideHud(Minecraft mc, boolean b) { if (mc.gui.hud.isHidden() != b) mc.gui.hud.toggle(); }
    public static void chat(Minecraft mc, Component msg) { if (mc.gui != null) mc.gui.hud.getChat().addClientSystemMessage(msg); }
    public static com.mojang.blaze3d.pipeline.RenderTarget target(Minecraft mc) { return mc.gameRenderer.mainRenderTarget(); }

    // ---- Befehls-Argumente
    public static com.mojang.brigadier.arguments.ArgumentType<String> word() { return net.minecraft.commands.arguments.StringArgument.word(); }
    public static com.mojang.brigadier.arguments.ArgumentType<String> greedy() { return net.minecraft.commands.arguments.StringArgument.greedyString(); }
    public static com.mojang.brigadier.arguments.ArgumentType<Integer> integer(int a, int b) { return net.minecraft.commands.arguments.IntegerArgument.integer(a, b); }

    // ---- Widgets
    public static boolean vis(AbstractWidget w) { return w.isVisible(); }
    public static void vis(AbstractWidget w, boolean b) { w.setVisible(b); }

    // ---- Tasten und Maus
    public static boolean key(int code) {
        try { return code >= 0 && InputConstants.isKeyDown(code); } catch (Throwable t) { return false; }
    }
    /** 0 = links, 1 = rechts. */
    public static boolean mouse(int b) {
        return (org.lwjgl.sdl.SDLMouse.SDL_GetMouseState((java.nio.FloatBuffer) null, (java.nio.FloatBuffer) null) & (b == 0 ? 1 : 4)) != 0;
    }
    public static KeyMapping mapping(String name, int code, KeyMapping.Category cat) { return new KeyMapping(name, code, cat); }
    public static InputConstants.Key keyOf(int code) { return InputConstants.Type.KEYBOARD.getOrCreate(code); }

    /** Ordner oder Webseite mit dem Standardprogramm oeffnen. */
    public static void open(java.net.URI uri) {
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            String[] cmd = os.contains("win") ? new String[]{"rundll32", "url.dll,FileProtocolHandler", uri.toString()}
                : os.contains("mac") ? new String[]{"open", uri.toString()} : new String[]{"xdg-open", uri.toString()};
            new ProcessBuilder(cmd).start();
        } catch (Exception ignored) {}
    }
}
