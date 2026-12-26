package de.emregk9;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

/** Das eigene Twitch-Chat-HUD (getrennt vom Minecraft-Chat). */
public final class TwitchHud {
    private static final int HEADER_H = 14;
    private static final int LINE_H = 10;
    private static final int PAD = 5;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());

    /** Zuletzt gezeichnete Flaeche (Bildschirm-Koordinaten) fuers Verschieben. */
    public static float bx, by, bw, bh;
    private static long drawnAt;

    /** Wurde das Chat-HUD gerade gezeichnet? (fuer das Ausweichen anderer HUDs) */
    public static boolean visibleRecently() { return System.currentTimeMillis() - drawnAt < 300; }

    private record Line(FormattedCharSequence text, int alpha, TwitchChat.Msg msg, boolean first) {}

    private TwitchHud() {}

    /** HUD-Callback (jeden Frame). */
    public static void render(GuiGraphics ctx, DeltaTracker tick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        if (mc.screen instanceof de.emregk9.ui.JScreen) return; // in EmreGK9-Screens nicht durchscheinen (Editor zeichnet selbst)
        EmreConfig cfg = EmreConfig.get();
        if (!cfg.enabled || EmreClient.hidden) return;
        draw(ctx, mc.screen instanceof ChatScreen, false);
    }

    /**
     * @param showAll  alles zeigen (kein Ausblenden), z. B. wenn der Chat offen ist
     * @param preview  Beispielnachrichten zeigen, wenn noch nichts da ist (Einstellungen)
     */
    public static void draw(GuiGraphics ctx, boolean showAll, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        Font tr = mc.font;
        EmreConfig cfg = EmreConfig.get();
        Gfx.apply();
        int sw = ctx.guiWidth();
        int sh = ctx.guiHeight();

        int w = cfg.width;
        int inner = w - PAD * 2 - 3;
        float s = cfg.scale;
        long now = System.currentTimeMillis();

        List<TwitchChat.Msg> msgs = TwitchChat.snapshot();
        boolean samples = false;
        if (preview && msgs.stream().noneMatch(m -> m.kind != TwitchChat.Kind.SYSTEM)) {
            msgs = new ArrayList<>(msgs);
            msgs.addAll(samples());
            samples = true;
        }

        // Zeilen von unten (neueste) nach oben sammeln
        List<Line> lines = new ArrayList<>();
        for (int i = msgs.size() - 1; i >= 0 && lines.size() < cfg.maxLines; i--) {
            TwitchChat.Msg m = msgs.get(i);
            int a = 255;
            if (cfg.fade && !showAll && !samples) {
                long age = now - m.time;
                long max = cfg.fadeSeconds * 1000L;
                if (age > max + 1000) break;
                if (age > max) a = (int) (255 * (1f - (age - max) / 1000f));
            }
            List<FormattedCharSequence> wl = wrapped(m, tr, inner, cfg);
            for (int j = wl.size() - 1; j >= 0 && lines.size() < cfg.maxLines; j--) {
                lines.add(0, new Line(wl.get(j), a, m, j == 0));
            }
        }

        // Mit Ausblenden und ohne sichtbare Nachrichten: HUD komplett weg (sauberes Bild)
        if (lines.isEmpty() && cfg.fade && !showAll) return;

        boolean placeholder = lines.isEmpty();
        int bodyH = (placeholder ? 1 : lines.size()) * LINE_H + 6;
        int h = HEADER_H + bodyH;

        float px = Math.max(0, Math.min(sw - w * s, cfg.x * sw));
        float py = Math.max(0, Math.min(sh - h * s, cfg.y * sh));
        bx = px; by = py; bw = w * s; bh = h * s; drawnAt = System.currentTimeMillis();

        int bgA = Math.round(cfg.bgOpacity * 2.55f);
        var mat = ctx.pose();
        mat.pushMatrix();
        mat.translate(px, py);
        mat.scale(s, s);

        // Karte: fast schwarz, kleiner Radius, Sunset-Verlauf als Leiste links
        Gfx.round(ctx, 0, 0, w, h, 3, (bgA << 24) | Gfx.BG);
        Gfx.sideBar(ctx, 0, 0, h, Gfx.ACC1, Gfx.ACC2);
        Gfx.hgrad(ctx, 3, HEADER_H - 1, w, HEADER_H, Gfx.alpha(Gfx.ACC1, 0xC0), Gfx.alpha(Gfx.ACC2, 0x00));

        // Status-Chip
        String chip = switch (TwitchChat.state) {
            case CONNECTED -> "LIVE";
            case CONNECTING -> "…";
            case ERROR -> "OFFLINE";
            case OFF -> "AUS";
        };
        int chipCol = switch (TwitchChat.state) {
            case CONNECTED -> Gfx.LIVE;
            case CONNECTING -> Gfx.WAIT;
            case ERROR -> Gfx.BAD;
            case OFF -> Gfx.MUTED;
        };
        int cx = PAD + 3;
        int cw = tr.width(chip) + 6;
        Gfx.round(ctx, cx, 2, cw, 9, 0, Gfx.alpha(chipCol, 0x40));
        if (Gfx.R() < 3) ctx.fill(cx, 2, cx + 1, 11, chipCol);
        ctx.drawString(tr, chip, cx + 4, 3, chipCol, false);
        String brand = "EMREGK9";
        int brandW = tr.width(brand);
        int chanX = cx + cw + 5, chanMax = w - PAD - brandW - 6 - chanX;
        boolean showBrand = chanMax >= 30;
        if (!showBrand) chanMax = w - PAD - chanX;
        String chan = EmreConfig.normalizeChannel(cfg.channel);
        while (chan.length() > 1 && tr.width(Component.literal(chan).withStyle(st -> st.withBold(true))) > chanMax) chan = chan.substring(0, chan.length() - 1);
        ctx.drawString(tr, Component.literal(chan).withStyle(st -> st.withBold(true)), chanX, 3, Gfx.TEXT);
        if (showBrand) ctx.drawString(tr, brand, w - PAD - brandW, 3, Gfx.alpha(Gfx.ACC2, 0x90), false);

        // Nachrichten
        int y = HEADER_H + 3;
        if (placeholder) {
            ctx.drawString(tr, "Noch keine Nachrichten …", PAD + 3, y, Gfx.MUTED);
        }
        for (Line l : lines) {
            if (l.alpha < 10) { y += LINE_H; continue; }
            int a = l.alpha;
            if (l.msg.mention && cfg.highlightMentions) {
                Gfx.hgrad(ctx, 3, y - 1, w, y + LINE_H - 1, Gfx.alpha(Gfx.ACC2, a * 0x50 / 255), Gfx.alpha(Gfx.ACC2, 0));
            } else if (l.msg.kind == TwitchChat.Kind.EVENT) {
                Gfx.hgrad(ctx, 3, y - 1, w, y + LINE_H - 1, Gfx.alpha(Gfx.ACC1, a * 0x50 / 255), Gfx.alpha(Gfx.ACC1, 0));
            }
            ctx.drawString(tr, l.text, PAD + 3, y, (a << 24) | (Gfx.TEXT & 0xFFFFFF));
            y += LINE_H;
        }

        mat.popMatrix();
    }

    // ---------------------------------------------------------------- Text bauen

    private static List<FormattedCharSequence> wrapped(TwitchChat.Msg m, Font tr, int width, EmreConfig cfg) {
        int key = (width * 4 + (cfg.timestamps ? 1 : 0) + (cfg.badges ? 2 : 0)) * 31 + Gfx.themeKey();
        if (m.cacheKey == key && m.cache instanceof List<?> cached) {
            @SuppressWarnings("unchecked") List<FormattedCharSequence> c = (List<FormattedCharSequence>) cached;
            return c;
        }
        List<FormattedCharSequence> out = tr.split(build(m, cfg.timestamps, cfg.badges), width);
        m.cache = out;
        m.cacheKey = key;
        return out;
    }

    /** Zeile fuer den normalen Minecraft-Chat (Option "Auch im MC-Chat"). */
    public static Component chatLine(TwitchChat.Msg m) {
        MutableComponent t = Component.literal("[Twitch] ").withStyle(s -> s.withColor(Gfx.ACC1 & 0xFFFFFF));
        return t.append(build(m, false, true));
    }

    private static MutableComponent build(TwitchChat.Msg m, boolean timestamps, boolean badges) {
        MutableComponent t = Component.empty();
        if (timestamps) {
            t.append(Component.literal(TIME.format(Instant.ofEpochMilli(m.time)) + " ").withStyle(s -> s.withColor(Gfx.MUTED & 0xFFFFFF)));
        }
        if (m.kind == TwitchChat.Kind.SYSTEM) {
            t.append(Component.literal(m.text).withStyle(s -> s.withColor(Gfx.MUTED & 0xFFFFFF).withItalic(true)));
            return t;
        }
        if (m.kind == TwitchChat.Kind.EVENT) {
            t.append(Component.literal("★ " + m.text).withStyle(s -> s.withColor(Gfx.ACC2 & 0xFFFFFF)));
            return t;
        }
        if (badges) {
            for (String b : m.badges) {
                String sym; int col;
                switch (b) {
                    case "broadcaster" -> { sym = "★"; col = 0xFF4D4D; }
                    case "moderator" -> { sym = "M"; col = 0x35D07F; }
                    case "vip" -> { sym = "V"; col = 0xFF5FD2; }
                    case "subscriber" -> { sym = "S"; col = Gfx.ACC1 & 0xFFFFFF; }
                    default -> { continue; }
                }
                final int c = col;
                t.append(Component.literal(sym + " ").withStyle(s -> s.withColor(c).withBold(true)));
            }
        }
        final int nc = m.color & 0xFFFFFF;
        t.append(Component.literal(m.user).withStyle(s -> s.withColor(nc).withBold(true)));
        if (m.kind == TwitchChat.Kind.ACTION) {
            t.append(Component.literal(" " + m.text).withStyle(s -> s.withColor(nc).withItalic(true)));
        } else {
            t.append(Component.literal(": ").withStyle(s -> s.withColor(Gfx.MUTED & 0xFFFFFF)));
            t.append(Component.literal(m.text).withStyle(s -> s.withColor(Gfx.TEXT & 0xFFFFFF)));
        }
        return t;
    }

    private static List<TwitchChat.Msg> samples() {
        List<TwitchChat.Msg> l = new ArrayList<>();
        l.add(sample("emregk9_live", "Willkommen im Stream! <3", 0xFFFF5FD2, List.of("broadcaster")));
        l.add(sample("Moderator", "So sieht eine Mod-Nachricht aus", 0xFF35D07F, List.of("moderator", "subscriber")));
        l.add(sample("Zuschauer", "Vorschau – echte Nachrichten erscheinen hier, sobald jemand schreibt", 0xFF1E90FF, List.of()));
        return l;
    }

    private static TwitchChat.Msg sample(String user, String text, int color, List<String> badges) {
        return new TwitchChat.Msg("", user, text, color, badges, TwitchChat.Kind.CHAT, false);
    }
}
