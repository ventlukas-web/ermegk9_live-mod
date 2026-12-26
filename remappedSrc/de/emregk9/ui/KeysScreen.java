package de.emregk9.ui;

import de.emregk9.Gfx;
import com.mojang.blaze3d.platform.InputConstants;
import de.emregk9.EmreClient;
import de.emregk9.core.Feature;
import de.emregk9.core.FeatureKeys;
import de.emregk9.core.Features;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/**
 * Tasten waehlen: links die EmreGK9-Tasten (Menue, Chat, HUD-Editor, Fullbright, Screenshot),
 * rechts eine Taste pro Feature zum An/Aus-Schalten. Klick auf die Taste, dann neue Taste druecken;
 * ESC entfernt die Belegung.
 */
public class KeysScreen extends JScreen {
    private record Row(String name, java.util.function.IntSupplier get, java.util.function.IntConsumer set) {}
    private final List<Row> left = new ArrayList<>(), right = new ArrayList<>();
    private Row waiting;
    private final List<Object[]> labels = new ArrayList<>();
    private static int page;
    private boolean ready;   // erst nach dem Loslassen aller Tasten neu abfragen

    public KeysScreen(Screen parent) { super("Tasten", parent); }

    private static int code(KeyMapping k) {
        try { return InputConstants.getKey(k.saveString()).getValue(); } catch (Throwable t) { return -1; }
    }

    private static void bind(KeyMapping k, int code) {
        k.setKey(code < 0 ? InputConstants.UNKNOWN : InputConstants.Type.KEYSYM.getOrCreate(code));
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }

    @Override
    protected void build() {
        left.clear(); right.clear(); labels.clear();
        left.add(new Row("Menü öffnen", () -> code(EmreClient.menuKey), c -> bind(EmreClient.menuKey, c)));
        left.add(new Row("Twitch-Chat ein/aus", () -> code(EmreClient.chatKey), c -> bind(EmreClient.chatKey, c)));
        left.add(new Row("HUD-Editor", () -> code(EmreClient.hudKey), c -> bind(EmreClient.hudKey, c)));
        left.add(new Row("Fullbright", () -> code(EmreClient.fullbrightKey), c -> bind(EmreClient.fullbrightKey, c)));
        left.add(new Row("Screenshot ohne HUD", () -> code(EmreClient.shotKey), c -> bind(EmreClient.shotKey, c)));
        left.add(new Row("Rechner öffnen", () -> code(EmreClient.calcKey), c -> bind(EmreClient.calcKey, c)));
        left.add(new Row("Notizen öffnen", () -> code(EmreClient.notesKey), c -> bind(EmreClient.notesKey, c)));
        left.add(new Row("Timer & Stoppuhr öffnen", () -> code(EmreClient.timerKey), c -> bind(EmreClient.timerKey, c)));
        for (Feature f : Features.all()) {
            if (!f.hasToggle() || f.id.equals("fullbright")) continue;
            right.add(new Row(f.name, () -> FeatureKeys.get(f), c -> FeatureKeys.set(f, c)));
        }

        int colW = Math.min(240, (width - 44) / 2), x1 = (width - colW * 2 - 16) / 2, x2 = x1 + colW + 16;
        int y0 = 52, rowH = 20, keyW = 84;
        int bottom = height - 40;
        int perPage = Math.max(1, (bottom - y0) / rowH);
        int pages = Math.max(1, (right.size() + perPage - 1) / perPage);
        page = Math.max(0, Math.min(page, pages - 1));

        for (int i = 0; i < left.size(); i++) addKey(left.get(i), x1, y0 + i * rowH, colW, keyW);
        for (int k = 0; k < perPage; k++) {
            int i = page * perPage + k;
            if (i >= right.size()) break;
            addKey(right.get(i), x2, y0 + k * rowH, colW, keyW);
        }
        if (pages > 1) {
            final int pg = page + 1, all = pages;
            button("◀", () -> { page = Math.max(0, page - 1); rebuildWidgets(); }, x2, bottom + 2, 24, 16, PLAIN);
            button("▶", () -> { page++; rebuildWidgets(); }, x2 + 28, bottom + 2, 24, 16, PLAIN);
            button(() -> pg + "/" + all, () -> {}, x2 + 56, bottom + 2, 30, 16, () -> GHOST);
        }
        button("Alle Feature-Tasten löschen", () -> { for (Feature f : Features.all()) FeatureKeys.set(f, -1); }, x1, height - 26, 150, 18, PLAIN);
        button("Fertig", this::onClose, width - 14 - 70, height - 26, 70, 18, ACCENT);
    }

    private void addKey(Row r, int x, int y, int colW, int keyW) {
        button(() -> r == waiting ? "> Taste <" : FeatureKeys.name(r.get().getAsInt()), () -> { waiting = r; ready = false; },
            x + colW - keyW, y, keyW, 18, () -> r == waiting ? ACCENT : PLAIN);
        labels.add(new Object[]{r.name(), x, y});
    }

    @Override
    protected void background(GuiGraphics ctx, int mx, int my) { panel(ctx, 4, 4, width - 8, height - 8); }

    @Override
    public boolean shouldCloseOnEsc() { return waiting == null; }

    @Override
    protected void foreground(GuiGraphics ctx, int mx, int my, float delta) {
        logo(ctx, 14, 12);
        ctx.drawString(font, "Tasten", 14 + logoW() + 8, 12, Gfx.MUTED, false);
        int colW = Math.min(240, (width - 44) / 2), x1 = (width - colW * 2 - 16) / 2, x2 = x1 + colW + 16;
        ctx.drawString(font, "— EMREGK9", x1, 38, Gfx.MUTED, false);
        ctx.drawString(font, "— FEATURE AN/AUS", x2, 38, Gfx.MUTED, false);
        for (Object[] l : labels) {
            int x = (int) l[1], y = (int) l[2];
            ctx.drawString(font, font.plainSubstrByWidth((String) l[0], colW - 84 - 8), x, y + 5, Gfx.TEXT, false);
        }
        String hint = waiting != null ? "Neue Taste drücken · ESC = Belegung entfernen" : "Auf eine Taste klicken, dann die neue Taste drücken";
        hint = font.plainSubstrByWidth(hint, width - 260);
        ctx.drawString(font, hint, x1 + 160, height - 21, waiting != null ? Gfx.ACC2 : Gfx.MUTED, false);
        capture();
    }

    /** Waehrend "> Taste <": naechste gedrueckte Taste uebernehmen. */
    private void capture() {
        if (waiting == null) return;
        long win = Minecraft.getInstance().getWindow().handle();
        boolean any = false;
        for (int code = GLFW.GLFW_KEY_SPACE; code <= GLFW.GLFW_KEY_LAST; code++) {
            if (GLFW.glfwGetKey(win, code) != GLFW.GLFW_PRESS) continue;
            any = true;
            if (!ready) continue;
            waiting.set().accept(code == GLFW.GLFW_KEY_ESCAPE ? -1 : code);
            waiting = null;
            return;
        }
        if (!any && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) ready = true;
    }

    @Override
    public void onClose() { waiting = null; super.onClose(); }
}
