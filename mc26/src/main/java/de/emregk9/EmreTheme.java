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
        new EmreTheme("mono",    "Mono",         0xFFFFFFFF, 0xFF9A9A9A, 0x111111, 0xFFF2F2F2, 0xFF9A9A9A),
        new EmreTheme("rosegold", "Roségold", 0xFFE8A598, 0xFFFFD9A0, 0x1C1415, 0xFFFFFAF3, 0xFFBCA5A0),
        new EmreTheme("pfirsich", "Pfirsich", 0xFFFFAB91, 0xFFFFD3B6, 0x1D1513, 0xFFFFF9F6, 0xFFC4A79E),
        new EmreTheme("barbie", "Hot Pink", 0xFFFF2E93, 0xFFFF9BD2, 0x1B0F17, 0xFFFFF3F9, 0xFFC47B9E),
        new EmreTheme("lavendel", "Lavendel", 0xFFB79CFF, 0xFFE3C8FF, 0x15121D, 0xFFFBF8FF, 0xFFABA1C4),
        new EmreTheme("galaxy", "Galaxie", 0xFF7A5CFF, 0xFFFF6FD8, 0x0F0D1C, 0xFFFFEDFA, 0xFF958BC4),
        new EmreTheme("neon", "Neon", 0xFF39FF88, 0xFF00E5FF, 0x0A1113, 0xFFE0FBFF, 0xFF7FC49A),
        new EmreTheme("cyber", "Cyberpunk", 0xFFFFE600, 0xFFFF2E88, 0x121016, 0xFFFFE5F0, 0xFFC4BB6B),
        new EmreTheme("eis", "Eis", 0xFFA5E9FF, 0xFFE6FBFF, 0x10171C, 0xFFFCFEFF, 0xFFA5BCC4),
        new EmreTheme("mint", "Minze", 0xFF7FFFD4, 0xFFC8FFE9, 0x0F1815, 0xFFF8FFFC, 0xFF97C4B5),
        new EmreTheme("smaragd", "Smaragd", 0xFF2ECC71, 0xFFA8E063, 0x0C1610, 0xFFF4FBEC, 0xFF7BB292),
        new EmreTheme("koralle", "Koralle", 0xFFFF7F6B, 0xFFFFC08A, 0x1A1212, 0xFFFFF7F0, 0xFFC49790),
        new EmreTheme("kirsche", "Kirsche", 0xFFE0304E, 0xFFFF8FA3, 0x180C10, 0xFFFFF1F3, 0xFFB97C86),
        new EmreTheme("honig", "Honig", 0xFFFFB300, 0xFFFFE082, 0x1A150B, 0xFFFFFBF0, 0xFFC4A96B),
        new EmreTheme("kaffee", "Kaffee", 0xFFC69C6D, 0xFFEBD3B0, 0x17120E, 0xFFFCF9F5, 0xFFB0A191),
        new EmreTheme("himmel", "Himmel", 0xFF5AA9FF, 0xFFB8DCFF, 0x0E141D, 0xFFF6FAFF, 0xFF8AA6C4),
        new EmreTheme("royal", "Royal", 0xFF4C6FFF, 0xFFC9A24B, 0x0E1120, 0xFFF8F3E9, 0xFF8592C4),
        new EmreTheme("discord", "Blurple", 0xFF5865F2, 0xFFEB459E, 0x15161C, 0xFFFCE8F3, 0xFF8A8EBF),
        new EmreTheme("twitch", "Twitch-Lila", 0xFF9146FF, 0xFFC8A2FF, 0x120E1A, 0xFFF8F3FF, 0xFF9E83C4),
        new EmreTheme("regenbogen", "Bonbon", 0xFFFF9A9E, 0xFFA18CD1, 0x17121A, 0xFFF3F1F9, 0xFFC4A1A2),
        new EmreTheme("nacht", "Mitternacht", 0xFF8892B0, 0xFF64FFDA, 0x0A101C, 0xFFECFFFA, 0xFF9A9EA8),
        new EmreTheme("gold", "Pures Gold", 0xFFFFD700, 0xFFFFF1A8, 0x18140A, 0xFFFFFDF4, 0xFFC4B66B),
        new EmreTheme("silber", "Silber", 0xFFC0C7D0, 0xFFF4F7FA, 0x13151A, 0xFFFDFEFE, 0xFFAEB0B4)
    );

    public static EmreTheme byId(String id) {
        for (EmreTheme t : ALL) if (t.id.equals(id)) return t;
        return ALL.get(0);
    }

    /** Aktuelles Theme laut Config (inkl. "Eigenes"). */
    public static EmreTheme current() {
        EmreConfig c = EmreConfig.get();
        if (c.vanilla) return new EmreTheme("vanilla", "Vanilla", 0xFFFFFFFF, 0xFFFFFFFF, 0x101010, 0xFFFFFFFF, 0xFFA0A0A0);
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
