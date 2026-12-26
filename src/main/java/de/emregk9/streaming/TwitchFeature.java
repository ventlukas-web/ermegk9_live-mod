package de.emregk9.streaming;

import de.emregk9.EmreConfig;
import de.emregk9.TwitchChat;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.core.Setting;

import java.util.List;

/** Der Twitch-Chat als Feature im Menue (Einstellungen liegen in emregk9.json). */
public class TwitchFeature extends Feature {
    public TwitchFeature() {
        super("twitch", "Twitch-Chat", "Chat von emregk9_live ingame als eigenes HUD. H = ein/ausblenden.", Category.CHAT, true);
        EmreConfig c = EmreConfig.get();
        custom(Setting.text("Kanal", () -> EmreConfig.get().channel, v -> {
            EmreConfig k = EmreConfig.get();
            String ch = EmreConfig.normalizeChannel(v);
            if (!ch.isEmpty()) { k.channel = ch; k.save(); }
        }));
        custom(Setting.action("Verbinden", () -> { TwitchChat.clear(); TwitchChat.reconnect(); }));
        custom(Setting.choice("Prüfen alle", () -> EmreConfig.get().checkSeconds, v -> save(k -> k.checkSeconds = v), List.of(2, 5, 10, 15, 30), List.of("2 s", "5 s", "10 s", "15 s", "30 s")));
        custom(Setting.action("Neu verbinden", de.emregk9.TwitchChat::reconnect));
        custom(Setting.choice("Zeilen", () -> EmreConfig.get().maxLines, v -> save(k -> k.maxLines = v), List.of(5, 8, 10, 12, 15, 20), List.of("5", "8", "10", "12", "15", "20")));
        custom(Setting.choice("Breite", () -> EmreConfig.get().width, v -> save(k -> k.width = v), List.of(180, 220, 260, 320, 380), List.of("180", "220", "260", "320", "380")));
        custom(Setting.choice("Größe", () -> EmreConfig.get().scale, v -> save(k -> k.scale = v), List.of(0.75f, 1.0f, 1.25f, 1.5f), List.of("75 %", "100 %", "125 %", "150 %")));
        custom(Setting.choice("Hintergrund", () -> EmreConfig.get().bgOpacity, v -> save(k -> k.bgOpacity = v), List.of(0, 25, 40, 55, 70, 85), List.of("0 %", "25 %", "40 %", "55 %", "70 %", "85 %")));
        custom(Setting.toggle("Abzeichen", () -> EmreConfig.get().badges, v -> save(k -> k.badges = v)));
        custom(Setting.toggle("Uhrzeit", () -> EmreConfig.get().timestamps, v -> save(k -> k.timestamps = v)));
        custom(Setting.toggle("Ausblenden", () -> EmreConfig.get().fade, v -> save(k -> k.fade = v)));
        custom(Setting.choice("Ausblenden nach", () -> EmreConfig.get().fadeSeconds, v -> save(k -> k.fadeSeconds = v), List.of(10, 20, 30, 60, 120), List.of("10 s", "20 s", "30 s", "60 s", "120 s")));
        custom(Setting.toggle("Subs / Raids", () -> EmreConfig.get().showEvents, v -> save(k -> k.showEvents = v)));
        custom(Setting.toggle("Erwähnungen hervorheben", () -> EmreConfig.get().highlightMentions, v -> save(k -> k.highlightMentions = v)));
        custom(Setting.toggle("Auch im MC-Chat", () -> EmreConfig.get().mirrorToChat, v -> save(k -> k.mirrorToChat = v)));
        custom(Setting.action("Chat leeren", TwitchChat::clear));
    }

    private static void save(java.util.function.Consumer<EmreConfig> f) {
        EmreConfig k = EmreConfig.get();
        f.accept(k);
        k.save();
    }

    @Override public boolean isOn() { return EmreConfig.get().enabled; }

    @Override
    public void setOn(boolean on) {
        EmreConfig k = EmreConfig.get();
        k.enabled = on;
        k.save();
        if (on) TwitchChat.reconnect();
    }
}
