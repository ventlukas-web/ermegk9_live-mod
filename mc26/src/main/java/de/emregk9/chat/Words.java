package de.emregk9.chat;

import java.util.Locale;

/** Wortlisten "a, b, c" gegen eine Chatzeile pruefen. */
final class Words {
    private Words() {}

    static String clean(String s) { return s.replaceAll("§.", "").replace('\u00A0', ' ').trim(); }

    static boolean any(String line, String list) {
        String l = line.toLowerCase(Locale.ROOT);
        for (String w : list.split(",")) {
            w = w.trim().toLowerCase(Locale.ROOT);
            if (w.length() >= 2 && l.contains(w)) return true;
        }
        return false;
    }
}
