package de.emregk9.tools;

import de.emregk9.Gfx;
import de.emregk9.SkinView;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.core.Ui;
import de.emregk9.ui.MenuScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

/** Grosser "HugoSMP beitreten"-Button im Hauptmenue (Server einstellbar) und ein EmreGK9-Knopf unten rechts. */
public class JoinButton extends Feature {
    private Button join, menu;

    public JoinButton() {
        super("join", "Beitreten-Button", "Großer Button im Hauptmenü: direkt auf den Server.", Category.SERVER, true);
        text("name", "Server-Name", "HugoSMP");
        text("ip", "Server-Adresse", "hugosmp.net");
        action("Jetzt beitreten", () -> connect(Minecraft.getInstance(), de.emregk9.C.screen(Minecraft.getInstance())));
    }

    @Override public boolean listed() { return false; }

    private String name() { String n = s("name", "HugoSMP").trim(); return n.isEmpty() ? "Server" : n; }

    private String ip() { String i = s("ip", "hugosmp.net").trim(); return i.isEmpty() ? "hugosmp.net" : i; }

    public void connect(Minecraft mc, Screen from) {
        ServerData info = new ServerData(name(), ip(), ServerData.Type.OTHER);
        ConnectScreen.startConnecting(from == null ? new TitleScreen() : from, mc, ServerAddress.parseString(ip()), info, false, null);
    }

    @Override
    public void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof TitleScreen)) return;
            join = null;
            if (isOn()) layoutJoin(client, screen);
            int menuY = screen.height - 34;
            // nach oben ausweichen, falls dort schon etwas liegt (z. B. Knoepfe anderer Mods)
            for (int tries = 0; tries < 10 && overlaps(screen, screen.width - 96, menuY, 88, 20); tries++) menuY -= 24;
            menu = Button.builder(Component.literal("EmreGK9"), b -> de.emregk9.C.setScreen(new MenuScreen(screen)))
                .bounds(screen.width - 96, menuY, 88, 20).build();
            Screens.getWidgets(screen).add(menu);
            // Vor jedem Bild pruefen: Launcher/Mods verschieben die Knoepfe manchmal erst nach dem Aufbau
            de.emregk9.C.before(screen, () -> keepFree(screen));
            de.emregk9.C.after(screen, (ctx, mx, my) -> paint(ctx, client, mx, my));
        });
    }

    private static boolean isKey(net.minecraft.client.gui.components.AbstractWidget w, String key) {
        return w.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t && t.getKey().equals(key);
    }

    private static boolean overlaps(Screen screen, int x, int y, int w, int h) { return overlaps(screen, x, y, w, h, null); }

    private static boolean overlaps(Screen screen, int x, int y, int w, int h, Object ignore) {
        for (var b : Screens.getWidgets(screen)) {
            if (!de.emregk9.C.vis(b) || b == ignore) continue;
            if (x < b.getX() + b.getWidth() && x + w > b.getX() && y < b.getY() + b.getHeight() && y + h > b.getY()) return true;
        }
        return false;
    }

    /**
     * Beitreten-Button oberhalb von Einzelspieler in den freien Platz setzen. Kein anderer Knopf wird verschoben;
     * ist die Stelle belegt, rueckt nur der Beitreten-Button weiter nach oben (oder wird weggelassen).
     */
    private void layoutJoin(Minecraft client, Screen screen) {
        net.minecraft.client.gui.components.AbstractWidget sp = null;
        for (var b : Screens.getWidgets(screen)) if (isKey(b, "menu.singleplayer")) { sp = b; break; }
        int bw = 200, bh = 20, gap = 4, x = screen.width / 2 - bw / 2;
        int top = screen.height;
        if (sp != null) { bw = sp.getWidth(); x = sp.getX(); top = sp.getY(); }
        else for (var b : Screens.getWidgets(screen)) if (b.getX() < x + bw && b.getX() + b.getWidth() > x) top = Math.min(top, b.getY());
        int y = top - bh - gap;
        while (y >= 4 && overlaps(screen, x, y, bw, bh)) y -= 4;
        if (y < 4) return; // kein freier Platz: lieber kein Knopf als etwas verdecken
        join = Button.builder(Component.literal(name() + " beitreten"), b -> connect(client, screen)).bounds(x, y, bw, bh).build();
        Screens.getWidgets(screen).add(join);
    }

    /**
     * Beitreten-Button darf nie etwas ueberdecken: liegt er auf einem anderen Knopf, rueckt er nach oben;
     * gibt es keinen Platz, wird er ausgeblendet (und faengt dann auch keine Klicks ab).
     */
    private void keepFree(Screen screen) {
        if (join == null) return;
        int x = join.getX(), w = join.getWidth(), h = join.getHeight();
        if (!overlaps(screen, x, join.getY(), w, h, join)) { if (!de.emregk9.C.vis(join)) { de.emregk9.C.vis(join, true); join.active = true; } return; }
        int top = screen.height;
        for (var b : Screens.getWidgets(screen)) if (b != join && b != menu && de.emregk9.C.vis(b) && b.getX() < x + w && b.getX() + b.getWidth() > x) top = Math.min(top, b.getY());
        int y = Math.min(join.getY(), top - h - 4);
        while (y >= 4 && overlaps(screen, x, y, w, h, join)) y -= 4;
        if (y >= 4) { join.setY(y); de.emregk9.C.vis(join, true); join.active = true; }
        else { de.emregk9.C.vis(join, false); join.active = false; }
    }

    /** Die beiden Knoepfe im Emre-Design ueber die Vanilla-Optik zeichnen. */
    private void paint(GuiGraphicsExtractor ctx, Minecraft mc, int mx, int my) {
        if (Gfx.vanilla()) return; // normale Minecraft-Knoepfe
        Gfx.apply();
        Screen ts = de.emregk9.C.screen(mc);
        if (ts != null && SkinView.ready()) {
            // Figur links neben den Hauptmenue-Knoepfen, nur wenn dort Platz ist
            int s = Math.min(6, Math.min((ts.width / 2 - 100 - 30) / 16, (ts.height - 70) / 32));
            if (s >= 2) SkinView.body(ctx, (ts.width / 2 - 100 - 16 * s) / 2, (ts.height - 32 * s) / 2 + 8, s);
        }
        if (join != null && de.emregk9.C.vis(join)) {
            boolean hover = join.isMouseOver(mx, my);
            int x = join.getX(), y = join.getY(), w = join.getWidth(), h = join.getHeight();
            Ui.tile(ctx, x, y, w, h, hover, true);
            String t = name() + " beitreten";
            ctx.text(mc.font, Component.literal(t).withStyle(st -> st.withBold(true)), x + (w - mc.font.width(t) - 1) / 2, y + (h - 8) / 2, 0xFF1A1016, false);
        }
        if (menu != null && de.emregk9.C.vis(menu)) {
            boolean hover = menu.isMouseOver(mx, my);
            int x = menu.getX(), y = menu.getY(), w = menu.getWidth(), h = menu.getHeight();
            Ui.tile(ctx, x, y, w, h, hover, false);
            String t = "EmreGK9";
            ctx.text(mc.font, t, x + (w - mc.font.width(t)) / 2, y + (h - 8) / 2, Gfx.ACC1, false);
        }
    }
}
