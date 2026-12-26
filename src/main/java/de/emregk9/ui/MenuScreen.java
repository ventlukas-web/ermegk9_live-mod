package de.emregk9.ui;

import de.emregk9.Gfx;
import de.emregk9.EmreConfig;
import de.emregk9.EmreTheme;
import de.emregk9.SkinView;
import de.emregk9.TwitchChat;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.core.Features;
import de.emregk9.core.Setting;
import de.emregk9.core.Store;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Das EmreGK9-Menue (Taste J): links die Bereiche, in der Mitte die Features als Karten (Schalter rechts),
 * rechts die Einstellungen des gewaehlten Features. Bereich "Themes" waehlt das Design.
 */
public class MenuScreen extends JScreen {
    private static Category cat = Category.CHAT;
    private static Feature sel;
    private static int cardPage, setPage;

    private int sideW = 92, detW, gridX, gridW, top = 30, bottom;
    /** Lage und Groesse des Menue-Fensters (deckt nicht den ganzen Bildschirm ab). */
    private int ox, oy, pw, ph, right;
    private final List<int[]> cards = new ArrayList<>();        // {x, y, w, h, index}
    private List<Feature> shown = new ArrayList<>();
    private final List<Object[]> setRows = new ArrayList<>();  // {Setting, x, y, w}
    private int perPageCards, sideEnd;
    /** Suchtext; solange er nicht leer ist, zeigt die Mitte Treffer aus allen Bereichen. */
    private static String query = "";
    private boolean typing;

    private static boolean searching() { return !query.isBlank(); }

    private record Goal(String name, String words, Runnable open) {}

    /** Fenster und Bereiche, die man ueber die Suche direkt oeffnen kann. */
    private List<Goal> goals() {
        List<Goal> l = new ArrayList<>(List.of(
            new Goal("HUD-Editor", "verschieben position anzeigen", () -> Screens.open(HudEditorScreen::new)),
            new Goal("Tasten", "keybind steuerung belegung", () -> Screens.open(KeysScreen::new)),
            new Goal("Anleitung", "hilfe tutorial erklärung", () -> Screens.open(TutorialScreen::new)),
            new Goal("Rechner", "taschenrechner rechnen", () -> Screens.open(CalculatorScreen::new)),
            new Goal("Notizen", "notes merken", () -> Screens.open(NotesScreen::new)),
            new Goal("Timer & Stoppuhr", "zeit wecker", () -> Screens.open(TimerScreen::new))));
        for (Category c : Category.values()) l.add(new Goal("Bereich " + c.label, c == Category.THEMES ? "farben design ecken rund deckkraft durchsichtig" : "",
            () -> { cat = c; query = ""; sel = null; cardPage = 0; setPage = 0; clearAndInit(); }));
        for (CommandList.Cmd x : CommandList.find(query)) l.add(new Goal(x.text(), x.desc(),
            () -> { pick(x); cat = Category.COMMANDS; query = ""; sel = null; cardPage = CommandList.ALL.indexOf(x) / Math.max(1, cmdsPerPage()); clearAndInit(); }));
        String q = query.toLowerCase().trim();
        l.removeIf(g -> !(g.name() + " " + g.words()).toLowerCase().contains(q));
        return l;
    }

    private static boolean matches(Feature f) {
        for (String w : query.toLowerCase().trim().split("\\s+")) {
            boolean hit = (f.name + " " + f.desc + " " + f.category.label).toLowerCase().contains(w);
            for (Setting x : f.settings()) if (!hit) hit = x.label.toLowerCase().contains(w);
            if (!hit) return false;
        }
        return true;
    }

    public MenuScreen(Screen parent) { super("EmreGK9", parent); }

    /** Menue direkt in einem Bereich oeffnen. */
    public static MenuScreen at(Screen parent, Category c) {
        cat = c; sel = null; cardPage = 0; setPage = 0;
        return new MenuScreen(parent);
    }

    @Override
    protected void build() {
        cards.clear(); setRows.clear();
        pw = Math.min(width, Math.max(390, Math.min(620, width * 72 / 100)));
        ph = Math.min(height, Math.max(242, Math.min(364, height * 80 / 100)));
        ox = (width - pw) / 2; oy = (height - ph) / 2; right = ox + pw;
        top = oy + 56;
        bottom = oy + ph - 10;
        detW = pw < 560 ? 150 : 176;
        gridX = ox + 10 + sideW + 8;
        gridW = right - gridX - detW - 18;
        if (gridW < 110) { detW = Math.max(120, right - gridX - 18 - 110); gridW = Math.max(60, right - gridX - detW - 18); }

        // Bereiche
        int y = top + 4;
        int n = Category.values().length;
        int avail = (bottom - 66) - y;                       // Platz bis zu den unteren Knoepfen
        int step = Math.max(12, Math.min(21, avail / n)), bh = Math.max(10, step - 3);
        for (Category c : Category.values()) {
            button(() -> c.label, () -> { cat = c; query = ""; sel = null; cardPage = 0; setPage = 0; clearAndInit(); }, ox + 14, y, sideW - 8, bh,
                () -> cat == c && !searching() ? ACCENT : GHOST);
            y += step;
        }
        sideEnd = y;
        button("Anleitung", () -> Screens.open(TutorialScreen::new), ox + 14, bottom - 62, sideW - 8, 14, PLAIN);
        button("Tasten", () -> Screens.open(KeysScreen::new), ox + 14, bottom - 46, sideW - 8, 14, PLAIN);
        button("HUD-Editor", () -> Screens.open(HudEditorScreen::new), ox + 14, bottom - 30, sideW - 8, 14, PLAIN);
        button("Fertig", this::close, ox + 14, bottom - 14, sideW - 8, 14, ACCENT);

        // Die zwei grossen Schalter fuer den Stil
        int half = (pw - 32) / 2;
        button(() -> "Vanilla", () -> style(true), ox + 14, oy + 30, half, 20, () -> EmreConfig.get().vanilla ? ACCENT : PLAIN);
        button(() -> "Emre Style", () -> style(false), ox + 18 + half, oy + 30, half, 20, () -> EmreConfig.get().vanilla ? PLAIN : ACCENT);

        // Suche ganz oben
        var search = field(right - detW - 10, oy + 7, detW, 18, query, 40, v -> {
            if (v.equals(query)) return;
            query = v; sel = null; cardPage = 0; setPage = 0; typing = true;
            clearAndInit();
        });
        search.setPlaceholder(Text.literal("Suchen …").styled(st -> st.withColor(Gfx.MUTED & 0xFFFFFF)));
        if (typing) { typing = false; setFocused(search); }

        if (cat == Category.THEMES && !searching()) { buildThemes(); return; }
        if (cat == Category.COMMANDS && !searching()) { buildCommands(); return; }

        // Schnellzugriff im Bereich Tools: die Fenster direkt oeffnen
        int qTop = 0;
        if (cat == Category.TOOLS && !searching()) {
            String[] ql = {"Rechner", "Notizen", "Timer & Stoppuhr"};
            Runnable[] qa = {() -> Screens.open(CalculatorScreen::new), () -> Screens.open(NotesScreen::new), () -> Screens.open(TimerScreen::new)};
            int qw = (gridW - 8) / 3;
            for (int i = 0; i < 3; i++) button(ql[i], qa[i], gridX + i * (qw + 4), top + 4, qw, 18, ACCENT);
            qTop = 24;
        }

        if (searching()) {
            List<Goal> gs = goals();
            int gn = Math.min(3, gs.size()), qw = (gridW - 4 * Math.max(0, gn - 1)) / Math.max(1, gn);
            for (int i = 0; i < gn; i++) button(gs.get(i).name(), gs.get(i).open(), gridX + i * (qw + 4), top + 4, qw, 18, ACCENT);
            if (gn > 0) qTop = 24;
        }

        // Feature-Karten
        shown = Features.in(cat);
        if (searching()) {
            shown = new ArrayList<>();
            for (Feature f : Features.all()) if (matches(f)) shown.add(f);
        }
        if (sel == null || !shown.contains(sel)) sel = shown.isEmpty() ? null : shown.get(0);
        int cw = 148, ch = 34, gap = 6;
        int cols = Math.max(1, (gridW + gap) / (cw + gap));
        cw = (gridW - (cols - 1) * gap) / cols;
        int rowsFit = Math.max(1, (bottom - top - 24 - qTop) / (ch + gap));
        perPageCards = cols * rowsFit;
        int pages = Math.max(1, (shown.size() + perPageCards - 1) / perPageCards);
        cardPage = Math.max(0, Math.min(cardPage, pages - 1));
        for (int k = 0; k < perPageCards; k++) {
            int idx = cardPage * perPageCards + k;
            if (idx >= shown.size()) break;
            Feature f = shown.get(idx);
            int cx = gridX + (k % cols) * (cw + gap), cy = top + 4 + qTop + (k / cols) * (ch + gap);
            cards.add(new int[]{cx, cy, cw, ch, idx});
            ButtonWidget main = button(() -> "", () -> { sel = f; setPage = 0; clearAndInit(); }, cx, cy, f.hasToggle() ? cw - 30 : cw, ch, () -> GHOST);
            main.setMessage(Text.literal(f.name));
            if (f.hasToggle()) {
                ButtonWidget t = button(() -> "", () -> { f.toggle(); f.changed(); }, cx + cw - 30, cy, 30, ch, () -> GHOST);
                t.setMessage(Text.literal(f.name + " an/aus"));
            }
        }
        if (pages > 1) {
            button("◀", () -> { cardPage = Math.max(0, cardPage - 1); clearAndInit(); }, gridX, bottom - 20, 24, 16, PLAIN);
            button("▶", () -> { cardPage++; clearAndInit(); }, gridX + 28, bottom - 20, 24, 16, PLAIN);
            final int pg = cardPage + 1, all = pages;
            button(() -> pg + "/" + all, () -> {}, gridX + 56, bottom - 20, 30, 16, () -> GHOST);
        }

        // Einstellungen des gewaehlten Features
        if (sel != null) buildSettings(sel);
    }

    private static int rowHeight(Setting s) { return s.kind == Setting.Kind.TEXT ? 32 : 22; }

    private void buildSettings(Feature f) {
        int x = right - detW - 10, w = detW - 12, y0 = top + 4 + 40, maxY = bottom - 24;
        List<Setting> ss = f.settings();
        // Seiten anhand der echten Zeilenhoehen bilden
        List<Integer> starts = new ArrayList<>();
        starts.add(0);
        int yy = y0;
        for (int i = 0; i < ss.size(); i++) {
            int rh = rowHeight(ss.get(i));
            if (yy + rh > maxY && yy > y0) { starts.add(i); yy = y0; }
            yy += rh;
        }
        setPage = Math.max(0, Math.min(setPage, starts.size() - 1));
        int from = starts.get(setPage), to = setPage + 1 < starts.size() ? starts.get(setPage + 1) : ss.size();
        int y = y0;
        for (int idx = from; idx < to; idx++) {
            Setting s = ss.get(idx);
            switch (s.kind) {
                case TOGGLE, CHOICE -> {
                    ButtonWidget b = button(() -> "", () -> { if (s.kind == Setting.Kind.TOGGLE) s.flip(); else s.next(); f.changed(); }, x + 6, y, w, 18, () -> GHOST);
                    b.setMessage(Text.literal(s.label));
                    setRows.add(new Object[]{s, x + 6, y, w});
                }
                case ACTION -> button(() -> s.label, () -> { s.action.run(); f.changed(); }, x + 6, y, w, 18, () -> PLAIN);
                case TEXT -> {
                    field(x + 6, y + 10, w, 18, s.text(), 300, v -> { s.setText(v); f.changed(); });
                    setRows.add(new Object[]{s, x + 6, y, w});
                }
            }
            y += rowHeight(s);
        }
        if (starts.size() > 1) {
            button("▲", () -> { setPage = Math.max(0, setPage - 1); clearAndInit(); }, x + 6, bottom - 20, 30, 16, PLAIN);
            button("▼", () -> { setPage++; clearAndInit(); }, x + 40, bottom - 20, 30, 16, PLAIN);
            final int pg = setPage + 1, all = starts.size();
            button(() -> pg + "/" + all, () -> {}, x + 74, bottom - 20, 30, 16, () -> GHOST);
        }
    }

    // ---------------------------------------------------------------- Commands

    private static CommandList.Cmd cmd = CommandList.ALL.get(0);
    private static String cmdText = CommandList.ALL.get(0).text();

    private static void pick(CommandList.Cmd c) { cmd = c; cmdText = c.text(); }

    private int cmdCols() { return gridW >= 280 ? 2 : 1; }
    private int cmdsPerPage() { return cmdCols() * Math.max(1, (bottom - top - 26) / 28); }

    private void buildCommands() {
        int cols = cmdCols(), per = cmdsPerPage(), cw = (gridW - (cols - 1) * 6) / cols;
        List<CommandList.Cmd> all = CommandList.ALL;
        int pages = (all.size() + per - 1) / per;
        cardPage = Math.max(0, Math.min(cardPage, pages - 1));
        for (int slot = 0; slot < per; slot++) {
            int k = cardPage * per + slot;
            if (k >= all.size()) break;
            CommandList.Cmd c = all.get(k);
            int cx = gridX + (slot % cols) * (cw + 6), cy = top + 4 + (slot / cols) * 28;
            cards.add(new int[]{cx, cy, cw, 25, k});
            button(() -> "", () -> { pick(c); clearAndInit(); }, cx, cy, cw, 25, () -> GHOST).setMessage(Text.literal(c.text()));
        }
        button("◀", () -> { cardPage = Math.max(0, cardPage - 1); clearAndInit(); }, gridX, bottom - 20, 24, 16, PLAIN);
        button("▶", () -> { cardPage++; clearAndInit(); }, gridX + 28, bottom - 20, 24, 16, PLAIN);
        final int pg = cardPage + 1;
        button(() -> pg + "/" + pages, () -> {}, gridX + 56, bottom - 20, 34, 16, () -> GHOST);
        int x = right - detW - 4, w = detW - 12;
        field(x, top + 54, w, 18, cmdText, 200, v -> cmdText = v);
        button("Ausführen", this::runCommand, x, top + 78, w, 18, ACCENT);
        button("Zurücksetzen", () -> { pick(cmd); clearAndInit(); }, x, top + 100, w, 18, PLAIN);
    }

    private void runCommand() {
        String t = cmdText.trim();
        if (t.startsWith("/")) t = t.substring(1);
        if (t.isEmpty()) return;
        Store.saveNow();
        net.minecraft.client.MinecraftClient.getInstance().setScreen(null);
        de.emregk9.core.Chat.command(t);
    }

    private void drawCommands(DrawContext ctx, int mx, int my) {
        for (int[] c : cards) {
            CommandList.Cmd x = CommandList.ALL.get(c[4]);
            boolean hover = mx >= c[0] && mx < c[0] + c[2] && my >= c[1] && my < c[1] + c[3];
            Gfx.box(ctx, c[0], c[1], c[2], c[3], hover ? Gfx.TILE_HOVER : Gfx.TILE, x == cmd ? Gfx.ACC1 : Gfx.LINE);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(x.text(), c[2] - 14), c[0] + 8, c[1] + 4, Gfx.ACC1, false);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(x.desc(), c[2] - 14), c[0] + 8, c[1] + 14, Gfx.MUTED, false);
        }
        int dx = right - detW - 2;
        ctx.drawText(textRenderer, Text.literal("Command").styled(st -> st.withBold(true)), dx, top + 8, Gfx.ACC1, false);
        ctx.drawText(textRenderer, textRenderer.trimToWidth(cmd.desc(), detW - 14), dx, top + 22, Gfx.TEXT, false);
        ctx.drawText(textRenderer, cmd.edit() ? "Werte hier anpassen:" : "Klick auf Ausführen:", dx, top + 40, Gfx.MUTED, false);
    }

    private void buildThemes() {
        int cw = 140, ch = 30, gap = 6;
        int cols = Math.max(1, (gridW + gap) / (cw + gap));
        cw = (gridW - (cols - 1) * gap) / cols;
        List<EmreTheme> all = EmreTheme.ALL;
        int rowsFit = Math.max(1, (bottom - top - 24) / (ch + gap));
        int per = cols * rowsFit, pages = Math.max(1, (all.size() + per - 1) / per);
        cardPage = Math.max(0, Math.min(cardPage, pages - 1));
        if (pages > 1) {
            button("◀", () -> { cardPage = Math.max(0, cardPage - 1); clearAndInit(); }, gridX, bottom - 20, 24, 16, PLAIN);
            button("▶", () -> { cardPage++; clearAndInit(); }, gridX + 28, bottom - 20, 24, 16, PLAIN);
        }
        for (int slot = 0; slot < per; slot++) {
            int k = cardPage * per + slot;
            if (k >= all.size()) break;
            EmreTheme t = all.get(k);
            int cx = gridX + (slot % cols) * (cw + gap), cy = top + 4 + (slot / cols) * (ch + gap);
            cards.add(new int[]{cx, cy, cw, ch, k});
            ButtonWidget b = button(() -> "", () -> { EmreConfig c = EmreConfig.get(); c.theme = t.id(); c.save(); }, cx, cy, cw, ch, () -> GHOST);
            b.setMessage(Text.literal(t.name()));
        }
        int x = right - detW - 10, w = detW - 12, y = top + 4 + 40;
        EmreConfig c = EmreConfig.get();
        field(x + 6, y, w, 18, c.customAcc1, 7, v -> { EmreConfig k = EmreConfig.get(); k.customAcc1 = v; k.save(); })
            .setPlaceholder(Text.literal("Farbe 1 #FFCF5C"));
        field(x + 6, y + 22, w, 18, c.customAcc2, 7, v -> { EmreConfig k = EmreConfig.get(); k.customAcc2 = v; k.save(); })
            .setPlaceholder(Text.literal("Farbe 2 #FFB8DE"));
        button(() -> "custom".equals(EmreConfig.get().theme) ? "Eigenes Theme ✓" : "Eigenes Theme benutzen", () -> {
            EmreConfig k = EmreConfig.get();
            k.theme = "custom".equals(k.theme) ? "emre" : "custom";
            k.save();
        }, x + 6, y + 44, w, 18, () -> "custom".equals(EmreConfig.get().theme) ? ACCENT : PLAIN);
        // Ecken fuer das ganze Design
        int[] radii = {0, 4, 7, 10, 14};
        String[] names = {"Eckig", "Leicht rund", "Rund", "Runder", "Sehr rund"};
        button(() -> {
            int r = EmreConfig.get().radius, k = 0;
            for (int i = 0; i < radii.length; i++) if (radii[i] == r) k = i;
            return "Ecken: " + names[k];
        }, () -> {
            EmreConfig k = EmreConfig.get();
            int i = 0;
            for (int j = 0; j < radii.length; j++) if (radii[j] == k.radius) i = j;
            k.radius = radii[(i + 1) % radii.length];
            k.save();
        }, x + 6, y + 78, w, 18, () -> PLAIN);
        button(() -> "Deckkraft: " + EmreConfig.get().menuOpacity + " %", () -> {
            EmreConfig k = EmreConfig.get();
            int[] o = {40, 55, 70, 85, 100};
            int i = 1;
            for (int j = 0; j < o.length; j++) if (o[j] == k.menuOpacity) i = j;
            k.menuOpacity = o[(i + 1) % o.length];
            k.save();
        }, x + 6, y + 100, w, 18, () -> PLAIN);
    }

    // ---------------------------------------------------------------- Zeichnen

    private void style(boolean vanilla) {
        EmreConfig k = EmreConfig.get();
        k.vanilla = vanilla;
        k.save();
        Gfx.apply();
        clearAndInit();
    }

    /** Fenster, durch das man das Spiel noch sieht (Deckkraft unter Themes). */
    private void glassPanel(DrawContext ctx) {
        int a = EmreConfig.get().menuOpacity * 255 / 100;
        Gfx.round(ctx, ox + 6, oy + 6, pw - 12, ph - 12, 0, Gfx.alpha(Gfx.BG, a));
        Gfx.sideBar(ctx, ox + 6, oy + 6, ph - 12, Gfx.ACC1, Gfx.ACC2);
    }

    @Override protected int dim() { return 0; }

    @Override
    public void close() {
        Store.saveNow();
        super.close();
    }

    @Override
    protected void background(DrawContext ctx, int mx, int my) {
        glassPanel(ctx);
        int dx = right - detW - 10;
        Gfx.box(ctx, dx, top, detW, bottom - top, Gfx.TILE, Gfx.LINE);
    }

    @Override
    protected void foreground(DrawContext ctx, int mx, int my, float delta) {
        int headW = SkinView.ready() && !Gfx.vanilla() ? 16 : 0;
        if (headW > 0) SkinView.head(ctx, ox + 14, oy + 9, 14);
        logo(ctx, ox + 14 + headW, oy + 14);
        drawSkin(ctx);
        String st = TwitchChat.state == TwitchChat.State.CONNECTED ? "LIVE" : null;
        if (st != null) de.emregk9.core.Ui.chip(ctx, textRenderer, st, right - detW - 48, oy + 12, Gfx.LIVE);
        int subX = ox + 14 + headW + logoW() + 8;
        ctx.drawText(textRenderer, textRenderer.trimToWidth((searching() ? "Suche" : cat.label), Math.max(0, right - detW - 54 - subX)), subX, oy + 14, Gfx.MUTED, false);

        if (cat == Category.THEMES && !searching()) { drawThemes(ctx, mx, my); return; }
        if (cat == Category.COMMANDS && !searching()) { drawCommands(ctx, mx, my); return; }

        for (int[] c : cards) {
            Feature f = shown.get(c[4]);
            boolean hover = mx >= c[0] && mx < c[0] + c[2] && my >= c[1] && my < c[1] + c[3];
            boolean isSel = f == sel;
            Gfx.box(ctx, c[0], c[1], c[2], c[3], hover ? Gfx.TILE_HOVER : Gfx.TILE, isSel ? Gfx.ACC1 : Gfx.LINE);
            if (f.hasToggle() && f.isOn()) Gfx.sideBar(ctx, c[0] + 1, c[1], c[3], Gfx.ACC1, Gfx.ACC2);
            int tw = c[2] - (f.hasToggle() ? 40 : 20);
            String nm = f.name;
            while (nm.length() > 1 && textRenderer.getWidth(Text.literal(nm).styled(s -> s.withBold(true))) > tw) nm = nm.substring(0, nm.length() - 1);
            if (!nm.equals(f.name)) nm = nm.substring(0, Math.max(1, nm.length() - 1)) + "…";
            ctx.drawText(textRenderer, Text.literal(nm).styled(s -> s.withBold(true)), c[0] + 8, c[1] + 6, Gfx.TEXT, false);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(f.desc, tw), c[0] + 8, c[1] + 19, Gfx.MUTED, false);
            if (f.hasToggle()) Gfx.toggle(ctx, c[0] + c[2] - 24, c[1] + (c[3] - 8) / 2, f.isOn());
            else ctx.drawText(textRenderer, "›", c[0] + c[2] - 12, c[1] + 13, Gfx.ACC2, false);
        }
        if (shown.isEmpty()) ctx.drawText(textRenderer, searching() ? "Nichts gefunden." : "Hier ist noch nichts.", gridX, top + 10, Gfx.MUTED, false);

        // Einstellungs-Spalte
        int dx = right - detW - 10;
        if (sel != null) {
            String tn = sel.name;
            while (tn.length() > 1 && textRenderer.getWidth(Text.literal(tn).styled(s -> s.withBold(true))) > detW - 16) tn = tn.substring(0, tn.length() - 1);
            ctx.drawText(textRenderer, Text.literal(tn).styled(s -> s.withBold(true)), dx + 8, top + 8, Gfx.ACC1, false);
            List<OrderedText> lines = textRenderer.wrapLines(Text.literal(sel.desc), detW - 16);
            for (int i = 0; i < Math.min(2, lines.size()); i++) ctx.drawText(textRenderer, lines.get(i), dx + 8, top + 20 + i * 10, Gfx.MUTED, false);
            if (sel.settings().isEmpty()) ctx.drawText(textRenderer, "Keine Einstellungen.", dx + 8, top + 48, Gfx.MUTED, false);
        }
        for (Object[] r : setRows) {
            Setting s = (Setting) r[0];
            int x = (int) r[1], y = (int) r[2], w = (int) r[3];
            if (s.kind == Setting.Kind.TEXT) { ctx.drawText(textRenderer, textRenderer.trimToWidth(s.label, w), x, y, Gfx.MUTED, false); continue; }
            boolean hover = mx >= x && mx < x + w && my >= y && my < y + 18;
            Gfx.box(ctx, x, y, w, 18, hover ? Gfx.TILE_HOVER : Gfx.TILE, hover ? Gfx.ACC1 : Gfx.LINE);
            if (s.kind == Setting.Kind.TOGGLE) {
                ctx.drawText(textRenderer, textRenderer.trimToWidth(s.label, w - 30), x + 5, y + 5, Gfx.TEXT, false);
                Gfx.toggle(ctx, x + w - 21, y + 5, s.on());
            } else {
                String v = s.shown();
                ctx.drawText(textRenderer, textRenderer.trimToWidth(s.label, w - textRenderer.getWidth(v) - 14), x + 5, y + 5, Gfx.TEXT, false);
                ctx.drawText(textRenderer, v, x + w - 5 - textRenderer.getWidth(v), y + 5, Gfx.ACC2, false);
            }
        }
    }

    /** emregk9_live als Figur im freien Platz unter den Bereichen (nur wenn genug Platz ist). */
    private void drawSkin(DrawContext ctx) {
        if (!SkinView.ready() || Gfx.vanilla()) return;
        int free = (bottom - 66) - sideEnd;
        int s = Math.min(4, (free - 6) / 32);
        if (s < 1) return;
        int w = 16 * s, h = 32 * s, x = ox + 14 + (sideW - 8 - w) / 2, y = sideEnd + (free - h) / 2;
        SkinView.body(ctx, x, y, s);
    }

    private void drawThemes(DrawContext ctx, int mx, int my) {
        List<EmreTheme> all = EmreTheme.ALL;
        String cur = EmreConfig.get().theme;
        for (int[] c : cards) {
            EmreTheme t = all.get(c[4]);
            boolean hover = mx >= c[0] && mx < c[0] + c[2] && my >= c[1] && my < c[1] + c[3];
            boolean on = t.id().equals(cur);
            Gfx.round(ctx, c[0], c[1], c[2], c[3], 0, 0xFF000000 | (t.bg() & 0xFFFFFF));
            int rr = Math.min(Gfx.R(), 4);
            Gfx.hgrad(ctx, c[0] + 1 + rr, c[1] + c[3] - 5, c[0] + c[2] - 1 - rr, c[1] + c[3] - 2, t.acc1(), t.acc2());
            ctx.fill(c[0] + 7, c[1] + 7, c[0] + 15, c[1] + 15, t.acc1());
            ctx.fill(c[0] + 17, c[1] + 7, c[0] + 25, c[1] + 15, t.acc2());
            ctx.drawText(textRenderer, textRenderer.trimToWidth(t.name(), c[2] - 48), c[0] + 31, c[1] + 8, t.text(), false);
            if (on) ctx.drawText(textRenderer, "✔", c[0] + c[2] - 13, c[1] + 8, t.acc1(), false);
            Gfx.outline(ctx, c[0], c[1], c[2], c[3], on ? t.acc1() : (hover ? Gfx.lerp(t.acc1(), 0, 0.4f) : Gfx.LINE));
        }
        int dx = right - detW - 10;
        ctx.drawText(textRenderer, Text.literal("Eigenes Theme").styled(s -> s.withBold(true)), dx + 8, top + 8, Gfx.ACC1, false);
        ctx.drawText(textRenderer, "Zwei Farben als #RRGGBB", dx + 8, top + 20, Gfx.MUTED, false);
        ctx.drawText(textRenderer, "eintragen und benutzen.", dx + 8, top + 30, Gfx.MUTED, false);
        ctx.drawText(textRenderer, Text.literal("Design").styled(s -> s.withBold(true)), dx + 8, top + 106, Gfx.ACC1, false);
    }
}
