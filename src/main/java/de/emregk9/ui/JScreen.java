package de.emregk9.ui;

import de.emregk9.Gfx;
import de.emregk9.core.Ui;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Basis fuer alle EmreGK9-Screens: Knoepfe sind unsichtbare Vanilla-Buttons (Klick, Tastatur, Sprachausgabe)
 * und werden im Emre-Design selbst gezeichnet. Eingabefelder bekommen einen eigenen Kasten.
 */
public abstract class JScreen extends Screen {
    public static final int ACCENT = 1, PLAIN = 0, GHOST = 2;

    protected record Btn(Button w, Supplier<String> label, Supplier<Integer> style) {}
    protected final List<Btn> btns = new ArrayList<>();
    protected final List<EditBox> fields = new ArrayList<>();
    protected final Screen parent;

    protected JScreen(String title, Screen parent) {
        super(Component.literal(title));
        this.parent = parent;
    }

    @Override
    protected final void init() {
        btns.clear();
        fields.clear();
        Gfx.apply();
        build();
    }

    protected abstract void build();

    protected Button button(Supplier<String> label, Runnable action, int x, int y, int w, int h, Supplier<Integer> style) {
        Button b = Button.builder(Component.empty(), x0 -> action.run()).bounds(x, y, w, h).build();
        b.setAlpha(0f);
        addRenderableWidget(b);
        btns.add(new Btn(b, label, style));
        return b;
    }

    protected Button button(String label, Runnable action, int x, int y, int w, int h, int style) {
        return button(() -> label, action, x, y, w, h, () -> style);
    }

    protected EditBox field(int x, int y, int w, int h, String value, int max, Consumer<String> onChange) {
        EditBox f = new EditBox(font, x + 5, y + (h - 8) / 2, w - 10, 10, Component.empty());
        f.setBordered(false);
        f.setMaxLength(max);
        f.setValue(value == null ? "" : value);
        if (onChange != null) f.setResponder(onChange);
        addRenderableWidget(f);
        fields.add(f);
        return f;
    }

    /** Kasten hinter einem Eingabefeld. */
    protected void fieldBox(GuiGraphicsExtractor ctx, EditBox f) {
        int x = f.getX() - 5, y = f.getY() - 5, w = f.getWidth() + 10, h = 18;
        Gfx.box(ctx, x, y, w, h, Gfx.TILE, f.isFocused() ? Gfx.ACC2 : Gfx.LINE);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
        Gfx.apply();
        if (dim() != 0) ctx.fill(0, 0, width, height, dim()); // kein Blur
        Gfx.glass(de.emregk9.EmreConfig.get().menuOpacity * 255 / 100);
        background(ctx, mouseX, mouseY);
        for (EditBox f : fields) if (f.isVisible()) fieldBox(ctx, f);
    }

    /** Abdunklung hinter dem Fenster (ARGB), 0 = keine. */
    protected int dim() { return 0x30000000; }

    /** Panels usw. hinter den Widgets. */
    protected void background(GuiGraphicsExtractor ctx, int mx, int my) {}

    /** Inhalt ueber den Widgets. */
    protected void foreground(GuiGraphicsExtractor ctx, int mx, int my, float delta) {}

    @Override
    public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
        super.extractRenderState(ctx, mouseX, mouseY, delta);
        for (Btn b : btns) {
            if (!b.w().visible) continue;
            drawBtn(ctx, b, mouseX, mouseY);
        }
        foreground(ctx, mouseX, mouseY, delta);
        Gfx.glass(255);
    }

    protected void drawBtn(GuiGraphicsExtractor ctx, Btn b, int mx, int my) {
        Button w = b.w();
        boolean hover = w.isMouseOver(mx, my) || w.isFocused();
        int st = b.style().get();
        String label = b.label().get();
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        if (st == GHOST) {
            if (hover) Gfx.round(ctx, x, y, bw, bh, 0, Gfx.TILE_HOVER);
        } else Ui.tile(ctx, x, y, bw, bh, hover, st == ACCENT);
        int col = st == ACCENT ? 0xFF1A1016 : Gfx.TEXT;
        String shown = font.width(label) > bw - 6 ? font.plainSubstrByWidth(label, bw - 10) + "…" : label;
        ctx.text(font, shown, x + (bw - font.width(shown)) / 2, y + (bh - 8) / 2, col, false);
    }

    /** Grosses Panel mit Verlaufs-Leiste. */
    protected static void panel(GuiGraphicsExtractor ctx, int x, int y, int w, int h) {
        Gfx.round(ctx, x, y, w, h, 0, Gfx.alpha(Gfx.BG, de.emregk9.EmreConfig.get().menuOpacity * 255 / 100));
        Gfx.sideBar(ctx, x, y, h, Gfx.ACC1, Gfx.ACC2);
    }

    /** Breite des fetten Logos (fett ist breiter als normaler Text). */
    protected int logoW() {
        return font.width(Component.literal("EMREGK9").withStyle(s -> s.withBold(true)));
    }

    /** Logo "EMREGK9" (EMRE in Theme-Farbe). */
    protected void logo(GuiGraphicsExtractor ctx, int x, int y) {
        ctx.text(font, Component.literal("EMRE").withStyle(s -> s.withColor(Gfx.ACC1 & 0xFFFFFF).withBold(true))
            .append(Component.literal("GK9").withStyle(s -> s.withColor(Gfx.TEXT & 0xFFFFFF).withBold(true))), x, y, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { Minecraft.getInstance().setScreen(parent); }
}
