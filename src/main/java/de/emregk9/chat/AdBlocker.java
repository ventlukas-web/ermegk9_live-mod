package de.emregk9.chat;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

/** Blendet Chatzeilen mit bestimmten Woertern aus. */
public class AdBlocker extends Feature {
    private int hidden;

    public AdBlocker() {
        super("adblock", "Werbeblocker", "Versteckt Chatzeilen mit deinen Wörtern.", Category.CHAT, false);
        text("words", "Verstecken (Komma)", "discord.gg, /is visit, /p visit, kauft bei");
        text("keep", "Nie verstecken (Komma)", "erhalten, received");
        action("Zähler anzeigen", () -> de.emregk9.core.Chat.info(hidden + " Zeilen versteckt."));
    }

    private boolean show(String raw) {
        if (!isOn()) return true;
        String l = Words.clean(raw);
        if (!Words.any(l, s("words", "discord.gg, /is visit, /p visit, kauft bei")) || Words.any(l, s("keep", "erhalten, received"))) return true;
        hidden++;
        return false;
    }

    @Override
    public void init() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((m, overlay) -> overlay || show(m.getString()));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((m, signed, sender, params, ts) -> show(m.getString()));
    }
}
