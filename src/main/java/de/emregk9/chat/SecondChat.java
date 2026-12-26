package de.emregk9.chat;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.RowsHud;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayDeque;
import java.util.List;

/** Zweites Chatfenster fuer wichtige Zeilen (private Nachrichten, dein Name, eigene Woerter). */
public class SecondChat extends RowsHud {
    private static final String DEF = "-> Du:, whispers to you, flüstert";
    private record Line(String text, long at) {}
    private final ArrayDeque<Line> lines = new ArrayDeque<>();

    public SecondChat() {
        super("chat2", "Zweiter Chat", "Wichtige Zeilen in eigenem Fenster, mit Ton.", Category.CHAT, false, 0.30f, 0.02f);
        text("words", "Zeilen mit (Komma)", DEF);
        bool("name", "Zeilen mit meinem Namen", true);
        bool("sound", "Ton", true);
        ints("max", "Zeilen", 5, List.of(3, 5, 8, 12), List.of("3", "5", "8", "12"));
        ints("sec", "Ausblenden nach", 60, List.of(20, 60, 300, 0), List.of("20 s", "1 min", "5 min", "nie"));
        action("Leeren", lines::clear);
    }

    @Override
    public void init() {
        ClientReceiveMessageEvents.GAME.register((m, overlay) -> { if (!overlay) add(m.getString()); });
        ClientReceiveMessageEvents.CHAT.register((m, signed, sender, params, ts) -> add(m.getString()));
    }

    private void add(String raw) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!isOn() || mc.player == null) return;
        String l = Words.clean(raw);
        boolean mine = b("name", true) && l.toLowerCase().contains(mc.player.getName().getString().toLowerCase());
        if (l.isEmpty() || !(mine || Words.any(l, s("words", DEF)))) return;
        lines.addLast(new Line(l, System.currentTimeMillis()));
        while (lines.size() > 12) lines.removeFirst();
        if (b("sound", true)) mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.7f);
    }

    @Override
    protected void rows(MinecraftClient mc, List<Row> out, boolean preview) {
        int sec = i("sec", 60), skip = Math.max(0, lines.size() - i("max", 5));
        long now = System.currentTimeMillis();
        for (Line l : lines) {
            if (skip-- > 0) continue;
            if (sec > 0 && now - l.at() > sec * 1000L) continue;
            String t = mc.textRenderer.getWidth(l.text()) > 240 ? mc.textRenderer.trimToWidth(l.text(), 234) + "…" : l.text();
            out.add(new Row(t, "", Gfx.TEXT));
        }
        if (out.isEmpty() && preview) out.add(new Row("Spieler -> Du: Hallo!", "", Gfx.TEXT));
    }
}
