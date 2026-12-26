package de.emregk9;

import java.util.List;

/** Themes fuer EmreGK9. "emre" ist der Standard. "custom" nutzt die eigenen Farben aus der Config. */
public record EmreTheme(String id, String name, int acc1, int acc2, int bg, int text, int muted) {

    public static final List<EmreTheme> ALL = List.of(
        new EmreTheme("emre",    "Gold & Rosa",  0xFFFFCF5C, 0xFFFFB8DE, 0x20161C, 0xFFFFF6EC, 0xFFCDB3BB),
        new EmreTheme("bubble",  "Bubblegum",    0xFFFF8FD8, 0xFF8FE3FF, 0x161222, 0xFFFFF2FB, 0xFFB0A3C2),
        new EmreTheme("sakura",  "Kirschblüte",  0xFFFF9EC4, 0xFFFFE1EC, 0x1C1418, 0xFFFFF4F8, 0xFFBFA3AF),
        new EmreTheme("sunset",  "Sunset",       0xFFFF6B6B, 0xFFFFB347, 0x141018, 0xFFFFF4E9, 0xFFA89C94),
        new EmreTheme("ocean",   "Ozean",        0xFF2EC4F1, 0xFF4AF2C8, 0x0D141A, 0xFFEAF8FF, 0xFF8FA8B5),
        new EmreTheme("forest",  "Wald",         0xFF6BCB77, 0xFFC9E265, 0x0F1610, 0xFFF1F7EC, 0xFF9AAA92),
        new EmreTheme("lava",    "Lava",         0xFFFF3D2E, 0xFFFFB000, 0x160C0A, 0xFFFFF1E8, 0xFFB09A90),
        new EmreTheme("mono",    "Mono",         0xFFFFFFFF, 0xFF9A9A9A, 0x111111, 0xFFF2F2F2, 0xFF9A9A9A)
    );

    public static EmreTheme byId(String id) {
        for (EmreTheme t : ALL) if (t.id.equals(id)) return t;
        return ALL.get(0);
    }

    /** Aktuelles Theme laut Config (inkl. "Eigenes"). */
    public static EmreTheme current() {
        EmreConfig c = EmreConfig.get();
        if ("custom".equals(c.theme)) {
            EmreTheme base = ALL.get(0);
            return new EmreTheme("custom", "Eigenes", parse(c.customAcc1, base.acc1), parse(c.customAcc2, base.acc2),
                base.bg, base.text, base.muted);
        }
        return byId(c.theme);
    }

    /** "#RRGGBB" -> 0xFFRRGGBB, sonst fallback. */
    public static int parse(String hex, int fallback) {
        try {
            String h = hex == null ? "" : hex.trim().replace("#", "");
            if (h.length() != 6) return fallback;
            return 0xFF000000 | Integer.parseInt(h, 16);
        } catch (Exception e) {
            return fallback;
        }
    }
}
