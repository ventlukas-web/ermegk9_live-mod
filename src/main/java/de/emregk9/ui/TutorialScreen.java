package de.emregk9.ui;

import de.emregk9.EmreClient;
import de.emregk9.Gfx;
import de.emregk9.SkinView;
import de.emregk9.core.Category;
import de.emregk9.core.Store;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Anleitung: die Figur von emregk9_live fuehrt mit einer Sprechblase durch die Mod. */
public class TutorialScreen extends JScreen {
    private record Step(String title, List<String> text, String tryLabel, Runnable tryIt) {}

    private static int page;
    private List<Step> steps;
    private int bx, by, bw, bh;

    public TutorialScreen(Screen parent) { super("Anleitung", parent); }

    private static String key(KeyMapping k) {
        return k == null || k.isUnbound() ? "(keine Taste)" : "[" + k.getTranslatedKeyMessage().getString() + "]";
    }

    private static Runnable menu(Category c) { return () -> Screens.open(p -> MenuScreen.at(p, c)); }

    private static List<Step> steps() {
        return List.of(
            new Step("Willkommen!", List.of("Das ist EmreGK9, die Mod für emregk9_live.",
                "Hier siehst du in ein paar Schritten, was sie kann.",
                "Du kannst die Anleitung jederzeit schließen und später im Menü wieder öffnen."), null, null),
            new Step("Das Menü", List.of("Mit " + key(EmreClient.menuKey) + " öffnest du das Menü.",
                "Links wählst du den Bereich, in der Mitte schaltest du Funktionen an und aus, rechts stellst du sie ein."),
                "Menü ansehen", menu(Category.HUD)),
            new Step("Anzeigen verschieben", List.of("Am Anfang ist nur der Twitch-Chat an. FPS, Rüstung, Tasten und mehr schaltest du im Menü unter HUD ein.",
                "Alle Anzeigen kannst du mit der Maus dahin ziehen, wo du sie haben willst."),
                "HUD-Editor öffnen", () -> Screens.open(HudEditorScreen::new)),
            new Step("Sehen und Kämpfen", List.of("Halte " + key(EmreClient.zoomKey) + " zum Zoomen.",
                "Unter Visuals findest du Fullbright, eigenes Fadenkreuz und Treffer-Effekte.",
                "Unter HUD gibt es CPS, Combo, Totem-Pops und das Kampf-Kit."),
                "Visuals ansehen", menu(Category.VISUALS)),
            new Step("Chat und Schutz", List.of("Der Second Chat zeigt nur wichtige Zeilen, der Adblocker versteckt den Rest.",
                "Bei großen /pay-Beträgen hält die Mod an. Schick den Befehl dann einfach nochmal ab."),
                "Chat ansehen", menu(Category.CHAT)),
            new Step("Für den Stream", List.of("Auktion: /auction start 500k 2m Elytra",
                "Giveaway: /giveaway start 5m 64 Diamanten",
                "Anti-Leak versteckt Erze und deine Koordinaten. " + key(EmreClient.chatKey) + " blendet den Twitch-Chat ein und aus."),
                "Stream ansehen", menu(Category.STREAM)),
            new Step("Design", List.of("Unter Themes änderst du die Farben. Standard ist Gold & Rosa."),
                "Themes ansehen", menu(Category.THEMES)),
            new Step("Fertig!", List.of("Alle Tasten kannst du selbst belegen, auch eigene Befehle wie /home.",
                "Viel Spaß beim Spielen!"), "Tasten einstellen", () -> Screens.open(KeysScreen::new)));
    }

    @Override
    protected void build() {
        steps = steps();
        page = Math.max(0, Math.min(page, steps.size() - 1));
        int figure = figureScale() * 16;
        bw = Math.min(300, width - figure - 60);
        bh = Math.min(170, height - 60);
        bx = (width - (figure + 24 + bw)) / 2 + figure + 24;
        by = (height - bh) / 2;
        Step s = steps.get(page);
        int y = by + bh - 26, third = (bw - 28) / 3;
        if (page > 0) button("Zurück", () -> { page--; rebuildWidgets(); }, bx + 8, y, third, 18, PLAIN);
        if (s.tryIt() != null) button(s.tryLabel(), s.tryIt(), bx + 8, y - 22, bw - 16, 18, PLAIN);
        button("Schließen", this::onClose, bx + 14 + third, y, third, 18, PLAIN);
        boolean last = page == steps.size() - 1;
        button(last ? "Los geht's" : "Weiter", () -> { if (last) { page = 0; onClose(); } else { page++; rebuildWidgets(); } },
            bx + 20 + 2 * third, y, third, 18, ACCENT);
    }

    private int figureScale() { return Math.max(2, Math.min(5, Math.min((height - 60) / 34, width / 80))); }

    @Override
    protected void background(GuiGraphicsExtractor ctx, int mx, int my) {
        panel(ctx, bx, by, bw, bh);
        for (int i = 0; i < 8; i++) ctx.fill(bx - 8 + i, by + 40 - i / 2, bx - 7 + i, by + 41 + i / 2, Gfx.alpha(Gfx.BG, de.emregk9.EmreConfig.get().menuOpacity * 255 / 100)); // Spitze der Sprechblase
    }

    @Override
    protected void foreground(GuiGraphicsExtractor ctx, int mx, int my, float delta) {
        Step st = steps.get(page);
        int sc = figureScale(), fx = bx - 24 - 16 * sc, bob = (int) Math.round(Math.sin(System.currentTimeMillis() / 400.0) * 2);
        SkinView.body(ctx, fx, (height - 32 * sc) / 2 + bob, sc);
        ctx.text(font, Component.literal(st.title()).withStyle(s -> s.withBold(true)), bx + 12, by + 10, Gfx.ACC1, false);
        String n = (page + 1) + "/" + steps.size();
        ctx.text(font, n, bx + bw - 10 - font.width(n), by + 10, Gfx.MUTED, false);
        Gfx.hgrad(ctx, bx + 12, by + 21, bx + 12 + (bw - 24) * (page + 1) / steps.size(), by + 23, Gfx.ACC1, Gfx.ACC2);
        int y = by + 30, end = by + bh - (st.tryIt() != null ? 52 : 30);
        for (String t : st.text()) {
            for (FormattedCharSequence l : font.split(Component.literal(t), bw - 24)) {
                if (y + 9 > end) return;
                ctx.text(font, l, bx + 12, y, Gfx.TEXT, false);
                y += 10;
            }
            y += 4;
        }
    }

    /** Beim ersten Mal in einer Welt automatisch zeigen. */
    public static void firstTime(net.minecraft.client.Minecraft mc) {
        if (mc.player == null || de.emregk9.C.screen(mc) != null || mc.player.tickCount < 60 || Store.bool("_tutorial", "seen", false)) return;
        Store.put("_tutorial", "seen", true);
        Store.saveNow();
        page = 0;
        de.emregk9.C.setScreen(new TutorialScreen(null));
    }
}
