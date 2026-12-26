package de.emregk9.ui;

import java.util.ArrayList;
import java.util.List;

/** Alle Befehle der Mod fuer den Commands-Reiter: Vorlage zum Bearbeiten, Beschreibung und ob noch etwas einzutragen ist. */
final class CommandList {
    record Cmd(String text, String desc, boolean edit) {}

    private CommandList() {}

    private static Cmd c(String t, String d) { return new Cmd(t, d, false); }
    private static Cmd e(String t, String d) { return new Cmd(t, d, true); }

    static final List<Cmd> ALL = List.of(
        c("/emre", "Menü öffnen"), c("/emre light", "Alle HUDs aus- oder einblenden"), c("/emre hud", "Anzeigen verschieben"), c("/emre tasten", "Tasten einstellen"), c("/emre anleitung", "Anleitung zeigen"),
        c("/laganalyse", "Alle Mods auf Lag durchsuchen"),
        e("/emre kanal emregk9", "Twitch-Kanal wechseln"), c("/emre an", "Twitch-Chat an"), c("/emre aus", "Twitch-Chat aus"), c("/emre leeren", "Twitch-Chat leeren"),
        e("/giveaway start 5m 64 Diamanten", "Giveaway starten"), c("/giveaway end", "Jetzt ziehen (Glücksrad)"), c("/giveaway reroll", "Neu ziehen"),
        c("/giveaway cancel", "Giveaway abbrechen"), c("/giveaway list", "Teilnehmer zeigen"),
        e("/auction start 500k 2m Elytra", "Auktion starten"), c("/auction status", "Stand der Auktion"), c("/auction pause", "Auktion anhalten"), c("/auction resume", "Auktion fortsetzen"),
        e("/auction extend 30", "Um Sekunden verlängern"), c("/auction end", "Auktion beenden"), c("/auction cancel", "Auktion abbrechen"), c("/auction reset", "Gebote zurücksetzen"),
        e("/auction queue add 500k 2m Elytra", "In die Warteschlange"), c("/auction queue", "Warteschlange zeigen"), c("/auction queue clear", "Warteschlange leeren"), c("/auction next", "Nächste Auktion starten"),
        c("/auction stats", "Auktions-Statistik"), c("/auction history", "Letzte Auktionen"), c("/auction tpa", "TPA zum Gewinner"), c("/auction tpahere", "Gewinner zu dir holen"),
        c("/werbung", "Werbetext senden"),
        e("/note add Text", "Notiz speichern"), c("/note list", "Notizen zeigen"), e("/note remove 1", "Notiz löschen"), c("/note clear", "Alle Notizen löschen"), c("/notes", "Notizen-Fenster"),
        e("/wp add Base", "Wegpunkt setzen"), c("/wp list", "Wegpunkte zeigen"), e("/wp remove Base", "Wegpunkt löschen"), c("/wp clear", "Alle Wegpunkte löschen"),
        e("/timer 5m Name", "Timer starten"), c("/timer cancel", "Alle Timer löschen"), c("/stopwatch start", "Stoppuhr starten"), c("/stopwatch stop", "Stoppuhr anhalten"),
        c("/stopwatch lap", "Runde nehmen"), c("/stopwatch reset", "Stoppuhr zurücksetzen"),
        e("/calc 5k*3", "Rechnen"), c("/shot", "Screenshot ohne HUD"), c("/shot hud", "Screenshot mit HUD"), c("/schem", "3D-Schematic-Vorschau"),
        c("/musik", "Musik-Fenster"), c("/musik login", "Mit Musikdienst verbinden"), c("/musik play", "Abspielen / Pause"), c("/musik next", "Nächstes Lied"), c("/musik prev", "Voriges Lied"), e("/musik vol 50", "Lautstärke"));

    static List<Cmd> find(String q) {
        String s = q.toLowerCase().trim();
        List<Cmd> l = new ArrayList<>();
        for (Cmd x : ALL) if ((x.text() + " " + x.desc()).toLowerCase().contains(s)) l.add(x);
        return l;
    }
}
