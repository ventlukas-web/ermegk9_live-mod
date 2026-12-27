package de.emregk9.streaming;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Chat;
import de.emregk9.core.HudFeature;
import de.emregk9.core.Notify;
import de.emregk9.core.Store;
import de.emregk9.core.Ui;
import de.emregk9.tools.Timers;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Auktion ("Action"): Gebote sind Zahlungen an dich, mehrere Zahlungen eines Spielers addieren sich.
 * Countdown-Ansagen, Anti-Snipe, Mindest-Erhoehung, Rueckzahlungs-Liste am Ende und ein eigenes HUD.
 */
public class Auction extends HudFeature {
    private static Auction self;
    private boolean active;
    private String item = "";
    private long startBid, end;
    private final Map<String, Long> bids = new LinkedHashMap<>();
    private String bestName;
    private long best;
    private final boolean[] said = new boolean[4];
    private static final int[] MARKS = {60, 30, 10, 5};
    private final List<String> feed = new ArrayList<>();
    // Warteschlange, Sofortkauf, Mindestpreis, Pause, Verlauf
    public record Queued(String item, long start, int sec, long buyNow, long reserve) {}
    private final List<Queued> queue = new ArrayList<>();
    private long buyNow, reserve;
    private boolean paused;
    private long pausedAt, nextAt;
    private String lastWinner;
    private record Result(String item, String winner, long price) {}
    private final List<Result> history = new ArrayList<>();
    private long totalSold;
    private long totalMs = 1, bidCount, shownUntil;
    private String endText = "";
    private boolean sold;

    public Auction() {
        super("auction", "Auktion", "Gebote = Zahlungen an dich · /auction start 500k 2m Elytra", Category.STREAM, true, 0.70f, 0.30f);
        self = this;
        text("item", "Item", "Elytra");
        text("start", "Startgebot", "100k");
        text("time", "Dauer", "2m");
        action("Auktion starten", () -> {
            long st = Payments.parseAmount(s("start", "100k"));
            int sec = Timers.parseDuration(s("time", "2m"));
            String err = start(s("item", "Elytra"), st, sec, Math.max(0, Payments.parseAmount(s("buynow", ""))), Math.max(0, Payments.parseAmount(s("reserve", ""))));
            if (err != null) Chat.info(err);
        });
        action("Beenden (Gewinner)", () -> finish(false));
        action("Abbrechen", () -> finish(true));
        action("+30 Sekunden", () -> extend(30));
        bool("announce", "Ansagen im Chat", true);
        bool("countdown", "Countdown 60/30/10/5 s", true);
        bool("antisnipe", "Anti-Snipe", true);
        ints("snipeWindow", "Anti-Snipe Fenster", 10, List.of(5, 10, 15, 20), List.of("5 s", "10 s", "15 s", "20 s"));
        ints("snipeTo", "Anti-Snipe Zeit", 15, List.of(10, 15, 20, 30), List.of("10 s", "15 s", "20 s", "30 s"));
        ints("minRaise", "Mindest-Erhöhung", 0, List.of(0, 1000, 10000, 50000, 100000), List.of("keine", "1k", "10k", "50k", "100k"));
        ints("view", "Anzeige", 0, List.of(0, 1), List.of("Ausführlich", "Kompakt"));
        text("buynow", "Sofortkauf (leer = aus)", "");
        text("reserve", "Mindestpreis (leer = aus)", "");
        action("Item aus Hand", () -> {
            var p = MinecraftClient.getInstance().player;
            if (p == null || p.getMainHandStack().isEmpty()) { Chat.info("Du hältst kein Item in der Hand."); return; }
            var st = p.getMainHandStack();
            Store.put(id, "item", (st.getCount() > 1 ? st.getCount() + "x " : "") + st.getName().getString());
            Chat.info("Item gesetzt: " + s("item", ""));
        });
        action("In Warteschlange", () -> {
            String err = enqueue(s("item", "Elytra"), Payments.parseAmount(s("start", "100k")), Timers.parseDuration(s("time", "2m")),
                Payments.parseAmount(s("buynow", "")), Payments.parseAmount(s("reserve", "")));
            Chat.info(err != null ? err : "In der Warteschlange (" + queue.size() + ").");
        });
        action("Nächste starten", () -> { String e = startNext(); if (e != null) Chat.info(e); });
        action("Warteschlange leeren", () -> { Chat.info(queue.size() + " Einträge entfernt."); queue.clear(); });
        action("Pause / Fortsetzen", () -> pause(!paused));
        action("Nur Gebote zurücksetzen", this::resetBids);
        action("TPA an Gewinner", () -> tpa(false));
        action("TPA-Here an Gewinner", () -> tpa(true));
        action("Statistik im Chat", this::stats);
        bool("autoqueue", "Auto-Warteschlange", true);
        ints("pauseBetween", "Pause zw. Auktionen", 10, List.of(0, 5, 10, 20, 30, 60), List.of("keine", "5 s", "10 s", "20 s", "30 s", "60 s"));
        text("pattern", "Zahlungs-Muster WindSMP (Regex)", Payments.DEFAULT);
        text("patternDe", "Zahlungs-Muster HugoSMP (Regex)", Payments.DEFAULT_DE);
        Payments.pattern = () -> s("pattern", Payments.DEFAULT);
        Payments.patternDe = () -> s("patternDe", Payments.DEFAULT_DE);
    }

    public static Auction get() { return self; }

    @Override public boolean listed() { return false; }

    @Override
    public void init() { Payments.register((p, a) -> MinecraftClient.getInstance().execute(() -> onPayment(p, a))); }

    private void say(String s) {
        if (b("announce", true)) Chat.say(s);
        else Chat.info(s);
    }

    public String start(String item, long startBid, int sec) {
        if (active) return "Es läuft schon eine Auktion.";
        if (item == null || item.isBlank()) return "Item fehlt.";
        if (startBid < 0) return "Startgebot ungültig (z. B. 500k).";
        if (sec < 10) return "Dauer ungültig (mindestens 10 s, z. B. 2m).";
        this.item = item.trim(); this.startBid = startBid;
        totalMs = sec * 1000L; bidCount = 0; shownUntil = 0;
        end = System.currentTimeMillis() + totalMs;
        bids.clear(); feed.clear(); best = 0; bestName = null;
        java.util.Arrays.fill(said, false);
        paused = false; nextAt = 0; buyNow = 0; reserve = 0;
        active = true;
        if (!isOn()) setOn(true);
        say("AUKTION: " + this.item + " | Start " + Payments.fmt(startBid) + " | " + Timers.fmtSec(sec) + " | Bieten = /pay an mich (Zahlungen addieren sich)");
        Notify.push("Auktion gestartet", this.item);
        return null;
    }

    /** Start mit Sofortkauf/Mindestpreis (0 = aus). */
    public String start(String item, long startBid, int sec, long buyNow, long reserve) {
        String err = start(item, startBid, sec);
        if (err != null) return err;
        this.buyNow = Math.max(0, buyNow); this.reserve = Math.max(0, reserve);
        if (this.buyNow > 0) say("Sofortkauf: " + Payments.fmt(this.buyNow));
        if (this.reserve > 0) say("Mit Mindestpreis.");
        return null;
    }

    public boolean active() { return active; }

    public String enqueue(String item, long st, int sec, long buy, long res) {
        if (item == null || item.isBlank()) return "Item fehlt.";
        if (st < 0) return "Startgebot ungültig (z. B. 500k).";
        if (sec < 10) return "Dauer ungültig (mindestens 10 s, z. B. 2m).";
        queue.add(new Queued(item.trim(), st, sec, Math.max(0, buy), Math.max(0, res)));
        return null;
    }

    public String startNext() {
        if (active) return "Es läuft schon eine Auktion.";
        if (queue.isEmpty()) return "Die Warteschlange ist leer.";
        Queued q = queue.remove(0);
        return start(q.item(), q.start(), q.sec(), q.buyNow(), q.reserve());
    }

    public List<Queued> queue() { return queue; }

    public void pause(boolean on) {
        if (!active) { Chat.info("Keine Auktion aktiv."); return; }
        if (on == paused) return;
        if (on) { paused = true; pausedAt = System.currentTimeMillis(); say("Auktion pausiert."); }
        else { end += System.currentTimeMillis() - pausedAt; paused = false; say("Auktion läuft weiter."); }
    }

    public void resetBids() {
        if (!active) { Chat.info("Keine Auktion aktiv."); return; }
        bids.clear(); feed.clear(); best = 0; bestName = null;
        Chat.info("Gebote zurückgesetzt.");
    }

    public void tpa(boolean here) {
        if (lastWinner == null) { Chat.info("Noch kein Gewinner."); return; }
        Chat.command((here ? "tpahere " : "tpa ") + lastWinner);
        Chat.info((here ? "TPA-Here" : "TPA") + " an " + lastWinner + " gesendet.");
    }

    public void stats() {
        Chat.info("Verkauft: " + history.stream().filter(r -> r.winner() != null).count() + " Auktionen · Umsatz " + Payments.fmt(totalSold));
    }

    public void history() {
        if (history.isEmpty()) { Chat.info("Noch keine Auktion beendet."); return; }
        for (int k = history.size() - 1; k >= Math.max(0, history.size() - 8); k--) {
            Result r = history.get(k);
            Chat.info(r.item() + " → " + (r.winner() == null ? "kein Verkauf" : r.winner() + " " + Payments.fmt(r.price())));
        }
    }

    public long nextMin() {
        long raise = i("minRaise", 0);
        return bestName == null ? startBid : best + Math.max(1, raise);
    }

    private void onPayment(String player, long amount) {
        if (!active) return; // keine Auktion: Zahlung wird ignoriert
        if (paused) { Chat.info(player + " hat während der Pause " + Payments.fmt(amount) + " gezahlt – wird gezählt."); }
        long total = bids.merge(player, amount, Long::sum);
        bidCount++;
        feed.add(0, player + " +" + Payments.fmt(amount));
        while (feed.size() > 5) feed.remove(feed.size() - 1);
        if (total >= nextMin() || (player.equals(bestName) && total > best)) {
            boolean newLeader = !player.equals(bestName);
            best = total; bestName = player;
            if (newLeader) say("Höchstgebot: " + Payments.fmt(total) + " von " + player);
            else Chat.info(player + " erhöht auf " + Payments.fmt(total));
            Notify.push("Neues Gebot", player + " · " + Payments.fmt(total));
            if (buyNow > 0 && total >= buyNow) { say("SOFORTKAUF von " + player + " für " + Payments.fmt(total) + "!"); finish(false); return; }
            long left = end - System.currentTimeMillis();
            if (b("antisnipe", true) && left < i("snipeWindow", 10) * 1000L) {
                end = System.currentTimeMillis() + i("snipeTo", 15) * 1000L;
                Chat.info("Anti-Snipe: Zeit wieder auf " + i("snipeTo", 15) + " s.");
            }
        } else {
            Chat.info(player + " hat " + Payments.fmt(total) + " geboten – zu wenig (mindestens " + Payments.fmt(nextMin()) + ").");
        }
    }

    public void extend(int sec) {
        if (!active) { Chat.info("Keine Auktion aktiv."); return; }
        end += sec * 1000L; totalMs = Math.max(totalMs, end - System.currentTimeMillis());
        Chat.info("Auktion +" + sec + " s.");
    }

    public void finish(boolean cancel) {
        if (!active) { Chat.info("Keine Auktion aktiv."); return; }
        active = false; paused = false;
        sold = !cancel && bestName != null && !(reserve > 0 && best < reserve);
        endText = cancel ? "ABGEBROCHEN" : sold ? "VERKAUFT" : bestName == null ? "KEINE GEBOTE" : "MINDESTPREIS NICHT ERREICHT";
        shownUntil = System.currentTimeMillis() + 10_000;
        if (cancel) {
            say("Auktion abgebrochen: " + item + ". Alle Gebote werden zurückgezahlt.");
            history.add(new Result(item, null, 0));
            refunds(null);
            scheduleNext();
            return;
        }
        if (bestName == null) { say("Auktion beendet: " + item + " – keine Gebote."); history.add(new Result(item, null, 0)); scheduleNext(); return; }
        if (reserve > 0 && best < reserve) {
            say("Mindestpreis nicht erreicht (" + Payments.fmt(reserve) + "): " + item + " wird nicht verkauft. Gebote werden zurückgezahlt.");
            history.add(new Result(item, null, 0));
            refunds(null);
            scheduleNext();
            return;
        }
        say("VERKAUFT: " + item + " an " + bestName + " für " + Payments.fmt(best) + "!");
        Notify.push("Verkauft!", bestName + " · " + Payments.fmt(best), Gfx.LIVE);
        lastWinner = bestName; totalSold += best;
        history.add(new Result(item, bestName, best));
        refunds(bestName);
        scheduleNext();
    }

    private void scheduleNext() {
        if (b("autoqueue", true) && !queue.isEmpty()) nextAt = System.currentTimeMillis() + i("pauseBetween", 10) * 1000L;
    }

    /** Liste aller, die zurueckbekommen (mit Klick zum Eintragen von /pay). */
    private void refunds(String winner) {
        boolean any = false;
        for (Map.Entry<String, Long> e : bids.entrySet()) {
            if (e.getKey().equals(winner)) continue;
            any = true;
            String cmd = "/pay " + e.getKey() + " " + e.getValue();
            MutableText t = Text.literal(e.getKey() + " " + Payments.fmt(e.getValue()) + "  ").styled(s -> s.withColor(Gfx.TEXT & 0xFFFFFF))
                .append(Text.literal("[Zurückzahlen]").styled(s -> s.withColor(Gfx.ACC2 & 0xFFFFFF).withBold(true)
                    .withClickEvent(de.emregk9.C.suggest(cmd))
                    .withHoverEvent(de.emregk9.C.hover(Text.literal(cmd)))));
            Chat.info(t);
        }
        if (any) Chat.info("Klick trägt /pay ein – Enter drückst du selbst.");
    }

    public void status() {
        if (!active) { Chat.info("Keine Auktion aktiv."); return; }
        Chat.info(item + (paused ? " (Pause)" : "") + " | noch " + Timers.fmtSec(Math.max(0, (end - System.currentTimeMillis()) / 1000)) + " | Höchstgebot "
            + (bestName == null ? "–" : Payments.fmt(best) + " von " + bestName) + " | " + bids.size() + " Bieter");
    }

    @Override
    public void tick(MinecraftClient mc) {
        if (!active) {
            if (nextAt > 0 && System.currentTimeMillis() >= nextAt) { nextAt = 0; String e = startNext(); if (e != null) Chat.info(e); }
            return;
        }
        if (paused) return;
        long left = (end - System.currentTimeMillis() + 999) / 1000;
        if (b("countdown", true)) for (int k = 0; k < MARKS.length; k++) {
            if (!said[k] && left <= MARKS[k] && left > MARKS[k] - 2) {
                said[k] = true;
                say("Auktion " + item + ": noch " + MARKS[k] + " s! Höchstgebot " + (bestName == null ? Payments.fmt(startBid) + " (Start)" : Payments.fmt(best)));
            }
        }
        if (left <= 0) finish(false);
    }

    // ---------------------------------------------------------------- HUD

    private static final int W = 214;

    @Override
    protected int[] size(MinecraftClient mc, TextRenderer tr, boolean preview) {
        if (!active && System.currentTimeMillis() > shownUntil && !preview) return null;
        return new int[]{W, board(null, mc, tr)};
    }

    @Override
    protected void paint(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int w, int h, boolean preview) { board(ctx, mc, tr); }

    private static void left(DrawContext c, TextRenderer tr, String t, int x, int y, int max, int col) {
        if (c != null) c.drawTextWithShadow(tr, tr.getWidth(t) > max ? tr.trimToWidth(t, max - 6) + "…" : t, x, y, col);
    }

    private static void right(DrawContext c, TextRenderer tr, String t, int x, int y, int col) {
        if (c != null) c.drawTextWithShadow(tr, t, x - tr.getWidth(t), y, col);
    }

    /** Kachel mit kleiner Ueberschrift und Wert. */
    private static void stat(DrawContext c, TextRenderer tr, int x, int y, int w, String name, String val, int col) {
        if (c == null) return;
        Gfx.round(c, x, y, w, 23, 0, 0x18FFFFFF);
        c.drawText(tr, tr.trimToWidth(name, w - 10), x + 6, y + 3, Gfx.MUTED, false);
        c.drawTextWithShadow(tr, tr.trimToWidth(val, w - 10), x + 6, y + 13, col);
    }

    /** Zeichnet die ganze Tafel und liefert ihre Hoehe; mit c == null wird nur gemessen. */
    private int board(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        long now = System.currentTimeMillis();
        boolean demo = !active && now > shownUntil, done = !active && !demo, full = i("view", 0) == 0;
        int x = 10, in = W - 20, r = W - 10, y = 8;
        long ms = active ? Math.max(0, (paused ? end - pausedAt : end - now)) : demo ? 83_000 : 0;
        boolean urgent = active && !paused && ms < 10_000;

        // Kopf
        String chip = demo ? "VORSCHAU" : done ? (sold ? "VERKAUFT" : "ENDE") : paused ? "PAUSE" : urgent ? "LETZTE CHANCE" : "LIVE";
        int cc = done ? (sold ? Gfx.LIVE : Gfx.BAD) : paused ? Gfx.WAIT : urgent ? Gfx.BAD : Gfx.LIVE;
        if (c != null) {
            Ui.gradient(c, tr, "AUKTION", x, y + 1);
            Ui.chip(c, tr, chip, r - tr.getWidth(chip) - 8, y - 1, cc);
        }
        y += 15;
        left(c, tr, demo ? "Elytra" : item, x, y, in, Gfx.TEXT);
        y += 13;

        // Zeit gross, daneben Hoechstgebot gross
        String time = done ? "0:00" : Timers.fmtSec((ms + 999) / 1000);
        long high = demo ? 2_500_000 : bestName == null ? startBid : best;
        String leader = demo ? "Spieler1" : bestName;
        if (c != null) {
            int tc = urgent && (now / 250) % 2 == 0 ? Gfx.TEXT : urgent ? Gfx.BAD : Gfx.ACC1;
            de.emregk9.C.pose(c).pushMatrix(); de.emregk9.C.pose(c).translate(x, y); de.emregk9.C.pose(c).scale(2f, 2f);
            c.drawTextWithShadow(tr, time, 0, 0, tc);
            de.emregk9.C.pose(c).popMatrix();
            String hi = "$" + Payments.fmt(high);
            de.emregk9.C.pose(c).pushMatrix(); de.emregk9.C.pose(c).translate(r - tr.getWidth(hi) * 1.5f, y); de.emregk9.C.pose(c).scale(1.5f, 1.5f);
            c.drawTextWithShadow(tr, hi, 0, 0, Gfx.ACC2);
            de.emregk9.C.pose(c).popMatrix();
        }
        String under = leader == null ? "Startgebot" : "von " + leader;
        right(c, tr, tr.trimToWidth(under, 110), r, y + 14, leader == null ? Gfx.MUTED : Gfx.TEXT);
        y += 26;
        if (c != null) Ui.bar(c, x, y, in, 3, demo ? 0.6f : Math.min(1f, ms / (float) Math.max(1, totalMs)));
        y += 8;

        if (done) {   // Ergebnis gross in der Mitte
            if (c != null) {
                Gfx.roundGrad(c, x, y, in, 20, Gfx.alpha(cc, 0x90), Gfx.alpha(cc, 0x40));
                String e = sold ? endText + " an " + bestName + " für $" + Payments.fmt(best) : endText;
                if (tr.getWidth(e) > in - 8) e = tr.trimToWidth(e, in - 14) + "…";
                c.drawTextWithShadow(tr, e, x + (in - tr.getWidth(e)) / 2, y + 6, Gfx.TEXT);
            }
            y += 25;
        }

        // Kennzahlen
        int third = (in - 8) / 3;
        long pot = 0;
        for (long v : bids.values()) pot += v;
        stat(c, tr, x, y, third, "Nächstes Gebot", "$" + Payments.fmt(demo ? 2_600_000 : nextMin()), Gfx.ACC1);
        stat(c, tr, x + third + 4, y, third, "Bieter", String.valueOf(demo ? 4 : bids.size()), Gfx.TEXT);
        stat(c, tr, x + 2 * (third + 4), y, third, "Zahlungen", String.valueOf(demo ? 9 : bidCount), Gfx.TEXT);
        y += 27;
        if (full) {
            stat(c, tr, x, y, third, "Startgebot", "$" + Payments.fmt(demo ? 500_000 : startBid), Gfx.TEXT);
            stat(c, tr, x + third + 4, y, third, "Eingezahlt", "$" + Payments.fmt(demo ? 5_100_000 : pot), Gfx.TEXT);
            String snipe = b("antisnipe", true) ? i("snipeWindow", 10) + " → " + i("snipeTo", 15) + " s" : "aus";
            stat(c, tr, x + 2 * (third + 4), y, third, "Anti-Snipe", snipe, Gfx.TEXT);
            y += 27;
            if (buyNow > 0 || reserve > 0) {
                int half = (in - 4) / 2;
                stat(c, tr, x, y, half, "Sofortkauf", buyNow > 0 ? "$" + Payments.fmt(buyNow) : "aus", Gfx.ACC2);
                boolean ok = best >= reserve;
                stat(c, tr, x + half + 4, y, half, "Mindestpreis", reserve <= 0 ? "keiner" : ok ? "erreicht" : "noch nicht erreicht", reserve <= 0 || ok ? Gfx.LIVE : Gfx.WAIT);
                y += 27;
            }
        }

        // Rangliste mit Balken
        List<Map.Entry<String, Long>> top = new ArrayList<>((demo ? Map.of("Spieler1", 2_500_000L, "Spieler2", 1_600_000L, "Spieler3", 1_000_000L) : bids).entrySet());
        top.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        if (!top.isEmpty()) {
            left(c, tr, "Rangliste", x, y + 1, in, Gfx.ACC1);
            y += 12;
            long max = Math.max(1, top.get(0).getValue());
            for (int k = 0; k < Math.min(full ? 5 : 3, top.size()); k++) {
                var e = top.get(k);
                String v = "$" + Payments.fmt(e.getValue());
                if (c != null) Gfx.round(c, x, y, Math.max(8, (int) (in * (e.getValue() / (double) max))), 12, 0, Gfx.alpha(k == 0 ? Gfx.ACC1 : Gfx.ACC2, k == 0 ? 0x50 : 0x28));
                left(c, tr, (k + 1) + ". " + e.getKey(), x + 5, y + 2, in - 16 - tr.getWidth(v), k == 0 ? Gfx.TEXT : Gfx.MUTED);
                right(c, tr, v, r - 4, y + 2, k == 0 ? Gfx.TEXT : Gfx.MUTED);
                y += 13;
            }
            if (top.size() > (full ? 5 : 3)) { left(c, tr, "+ " + (top.size() - (full ? 5 : 3)) + " weitere", x + 5, y + 1, in, Gfx.MUTED); y += 11; }
            y += 3;
        }
        if (full) {
            List<String> live = demo ? List.of("Spieler1 +900k", "Spieler2 +600k") : feed;
            if (!live.isEmpty()) {
                left(c, tr, "Letzte Gebote", x, y + 1, in, Gfx.ACC1);
                y += 11;
                for (int k = 0; k < Math.min(4, live.size()); k++) { left(c, tr, live.get(k), x + 5, y, in - 5, k == 0 ? Gfx.TEXT : Gfx.MUTED); y += 10; }
                y += 3;
            }
            if (!queue.isEmpty()) {
                left(c, tr, "Danach: " + queue.get(0).item() + (queue.size() > 1 ? "  (+" + (queue.size() - 1) + ")" : ""), x, y, in, Gfx.MUTED);
                y += 11;
            }
            if (totalSold > 0) {
                left(c, tr, "Bisher verkauft: $" + Payments.fmt(totalSold), x, y, in, Gfx.MUTED);
                y += 11;
            }
        }
        if (!done) {
            String me = mc.player == null ? "Name" : mc.player.getName().getString();
            if (c != null) Gfx.round(c, x, y, in, 14, 0, 0x22FFFFFF);
            String how = "Mitbieten: /pay " + me + " <Betrag>";
            if (tr.getWidth(how) > in - 8) how = tr.trimToWidth(how, in - 12);
            if (c != null) c.drawTextWithShadow(tr, how, x + (in - tr.getWidth(how)) / 2, y + 3, Gfx.TEXT);
            y += 18;
        }
        return y + 2;
    }
}
