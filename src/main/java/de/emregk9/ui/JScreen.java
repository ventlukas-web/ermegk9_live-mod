package de.emregk9.ui;

import de.emregk9.Gfx;
import de.emregk9.core.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Basis fuer alle EmreGK9-Screens: Knoepfe sind unsichtbare Vanilla-Buttons (Klick, Tastatur, Sprachausgabe)
 * und werden im Emre-Design selbst gezeichnet. Eingabefelder bekommen einen eigenen Kasten.
 */
public abstract class JScreen extends Screen {
    public static final int ACCENT = 1, PLAIN = 0, GHOST = 2;

    protected record Btn(ButtonWidget w, Supplier<String> label, Supplier<Integer> style) {}
    protected final List<Btn> btns = new ArrayList<>();
    protected final List<TextFieldWidget> fields = new ArrayList<>();
    protected final Screen parent;

    protected JScreen(String title, Screen parent) {
        super(Text.literal(title));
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

    protected ButtonWidget button(Supplier<String> label, Runnable action, int x, int y, int w, int h, Supplier<Integer> style) {
        ButtonWidget b = ButtonWidget.builder(Text.empty(), x0 -> action.run()).dimensions(x, y, w, h).build();
        b.setAlpha(0f);
        addDrawableChild(b);
        btns.add(new Btn(b, label, style));
        return b;
    }

    protected ButtonWidget button(String label, Runnable action, int x, int y, int w, int h, int style) {
        return button(() -> label, action, x, y, w, h, () -> style);
    }

    protected TextFieldWidget field(int x, int y, int w, int h, String value, int max, Consumer<String> onChange) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, x + 5, y + (h - 8) / 2, w - 10, 10, Text.empty());
        f.setDrawsBackground(false);
        f.setMaxLength(max);
        f.setText(value == null ? "" : value);
        if (onChange != null) f.setChangedListener(onChange);
        addDrawableChild(f);
        fields.add(f);
        return f;
    }

    /** Kasten hinter einem Eingabefeld. */
    protected void fieldBox(DrawContext ctx, TextFieldWidget f) {
        int x = f.getX() - 5, y = f.getY() - 5, w = f.getWidth() + 10, h = 18;
        Gfx.box(ctx, x, y, w, h, Gfx.TILE, f.isFocused() ? Gfx.ACC2 : Gfx.LINE);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Gfx.apply();
        if (dim() != 0) ctx.fill(0, 0, width, height, dim()); // kein Blur
        Gfx.glass(de.emregk9.EmreConfig.get().menuOpacity * 255 / 100);
        background(ctx, mouseX, mouseY);
        for (TextFieldWidget f : fields) if (f.isVisible()) fieldBox(ctx, f);
    }

    /** Abdunklung hinter dem Fenster (ARGB), 0 = keine. */
    protected int dim() { return 0x30000000; }

    /** Panels usw. hinter den Widgets. */
    protected void background(DrawContext ctx, int mx, int my) {}

    /** Inhalt ueber den Widgets. */
    protected void foreground(DrawContext ctx, int mx, int my, float delta) {}

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Die Vanilla-Knoepfe nur fuer Klicks benutzen, nicht zeichnen (sonst steht ihr Text in 1.21.4/1.21.5 doppelt da)
        List<ButtonWidget> hiddenBtns = new ArrayList<>();
        for (Btn b : btns) if (b.w().visible) { hiddenBtns.add(b.w()); b.w().visible = false; }
        super.render(ctx, mouseX, mouseY, delta);
        for (ButtonWidget w : hiddenBtns) w.visible = true;
        for (Btn b : btns) {
            if (!b.w().visible) continue;
            drawBtn(ctx, b, mouseX, mouseY);
        }
        foreground(ctx, mouseX, mouseY, delta);
        Gfx.glass(255);
    }

    protected void drawBtn(DrawContext ctx, Btn b, int mx, int my) {
        ButtonWidget w = b.w();
        boolean hover = w.isMouseOver(mx, my) || w.isFocused();
        int st = b.style().get();
        String label = b.label().get();
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        if (st == GHOST) {
            if (hover) Gfx.round(ctx, x, y, bw, bh, 0, Gfx.TILE_HOVER);
        } else Ui.tile(ctx, x, y, bw, bh, hover, st == ACCENT);
        int col = st == ACCENT && !Gfx.vanilla() ? 0xFF1A1016 : st == ACCENT ? 0xFFFFFFA0 : Gfx.TEXT;
        String shown = textRenderer.getWidth(label) > bw - 6 ? textRenderer.trimToWidth(label, bw - 10) + "…" : label;
        ctx.drawText(textRenderer, shown, x + (bw - textRenderer.getWidth(shown)) / 2, y + (bh - 8) / 2, col, false);
    }

    /** Grosses Panel mit Verlaufs-Leiste. */
    protected static void panel(DrawContext ctx, int x, int y, int w, int h) {
        Gfx.round(ctx, x, y, w, h, 0, Gfx.alpha(Gfx.BG, de.emregk9.EmreConfig.get().menuOpacity * 255 / 100));
        Gfx.sideBar(ctx, x, y, h, Gfx.ACC1, Gfx.ACC2);
    }

    /** Breite des fetten Logos (fett ist breiter als normaler Text). */
    protected int logoW() {
        return textRenderer.getWidth(Text.literal("EMREGK9").styled(s -> s.withBold(true)));
    }

    /** Logo "EMREGK9" (EMRE in Theme-Farbe). */
    protected void logo(DrawContext ctx, int x, int y) {
        ctx.drawTextWithShadow(textRenderer, Text.literal("EMRE").styled(s -> s.withColor(Gfx.ACC1 & 0xFFFFFF).withBold(true))
            .append(Text.literal("GK9").styled(s -> s.withColor(Gfx.TEXT & 0xFFFFFF).withBold(true))), x, y, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void close() { MinecraftClient.getInstance().setScreen(parent); }
}
