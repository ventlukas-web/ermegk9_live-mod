package de.emregk9.chat;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Chat;
import de.emregk9.core.Feature;
import de.emregk9.core.Notify;
import de.emregk9.streaming.Payments;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;

import java.util.Locale;

/** Haelt grosse /pay-Betraege und Befehle an gesperrte Spieler an, bis du den Befehl nochmal schickst. */
public class PayGuard extends Feature {
    private String pending = "";
    private long at;

    public PayGuard() {
        super("payguard", "Pay- & TPA-Schutz", "Fragt bei großen /pay und bei gesperrten Spielern nach.", Category.CHAT, true);
        text("limit", "Nachfragen ab (z. B. 1m)", "1m");
        text("names", "Gesperrte Spieler (Komma)", "");
    }

    @Override public void init() { ClientSendMessageEvents.ALLOW_COMMAND.register(this::allow); }

    private boolean listed(String name) {
        for (String n : s("names", "").split(",")) if (!n.isBlank() && n.trim().equalsIgnoreCase(name)) return true;
        return false;
    }

    private boolean allow(String cmd) {
        if (!isOn()) return true;
        String[] p = cmd.trim().split("\\s+");
        String c = p[0].toLowerCase(Locale.ROOT);
        boolean pay = c.equals("pay"), tpa = c.startsWith("tpa") || c.equals("tpaccept");
        if (!(pay || tpa) || p.length < 2) return true;
        String why = null;
        if (listed(p[1])) why = p[1] + " steht auf deiner Sperrliste";
        else if (pay && p.length > 2) {
            long limit = Payments.parseAmount(s("limit", "1m"));
            if (limit > 0 && Payments.parseAmount(p[2]) >= limit) why = "Großer Betrag: $" + p[2] + " an " + p[1];
        }
        if (why == null) return true;
        long now = System.currentTimeMillis();
        if (cmd.equals(pending) && now - at < 10_000) { pending = ""; return true; }
        pending = cmd; at = now;
        Notify.push("Angehalten", why, Gfx.BAD);
        Chat.info(why + ". Zum Bestätigen denselben Befehl innerhalb von 10 Sekunden nochmal senden.");
        return false;
    }
}
