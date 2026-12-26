package de.emregk9;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Einstellungen von EmreGK9 (config/emregk9.json). */
public class EmreConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("emregk9.json");
    private static EmreConfig instance;

    /** Twitch-Chat-HUD an/aus (trennt auch die Verbindung). */
    public boolean enabled = true;
    /** Alle wie viele Sekunden die Twitch-Verbindung geprueft wird. */
    public int checkSeconds = 5;
    /** Twitch-Kanal, dessen Chat angezeigt wird. */
    public String channel = "emregk9";

    // Position als Anteil der Bildschirmgroesse (0..1), damit es bei jeder GUI-Skalierung passt
    public float x = 0.01f;
    public float y = 0.08f;
    /** Breite des HUDs in Pixeln (vor Skalierung). */
    public int width = 220;
    /** Groesse des HUDs. */
    public float scale = 1.0f;
    /** Maximale Zeilen im HUD. */
    public int maxLines = 10;
    /** Hintergrund-Deckkraft in Prozent. */
    public int bgOpacity = 55;

    /** Alte Nachrichten ausblenden (bei offenem Chat wird alles gezeigt). */
    public boolean fade = false;
    public int fadeSeconds = 30;

    public boolean badges = true;
    public boolean timestamps = false;
    /** Twitch-Nachrichten zusaetzlich in den normalen Minecraft-Chat schreiben. */
    public boolean mirrorToChat = false;
    /** Nachrichten hervorheben, in denen dein Minecraft-Name vorkommt. */
    public boolean highlightMentions = true;
    /** Subs, Resubs, Gift-Subs und Raids anzeigen. */
    public boolean showEvents = true;


    /** Eckenradius fuer das ganze Design: 0 = eckig ... 8 = sehr rund. */
    public int radius = 10;
    /** Stand der Einstellungen, damit neue Standardwerte einmalig uebernommen werden. */
    public int version = 0;
    /** true = alles sieht aus wie normales Minecraft, false = Emre Style. */
    public boolean vanilla = false;
    /** Deckkraft des Menues in Prozent. */
    public int menuOpacity = 55;

    /** Theme-ID (siehe EmreTheme), "custom" = eigene Farben. */
    public String theme = "emre";
    public String customAcc1 = "#FFCF5C";
    public String customAcc2 = "#FFB8DE";

    public static EmreConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                instance = GSON.fromJson(Files.readString(FILE), EmreConfig.class);
            }
        } catch (Exception ignored) {
        }
        if (instance == null) instance = new EmreConfig();
        instance.sanitize();
        instance.save();
    }

    private void sanitize() {
        if (channel == null) channel = "emregk9";
        if (theme == null || theme.isEmpty()) theme = "emre";
        if (customAcc1 == null) customAcc1 = "#FFCF5C";
        if (customAcc2 == null) customAcc2 = "#FFB8DE";
        channel = normalizeChannel(channel);
        if (version < 2) { version = 2; radius = 10; menuOpacity = 55; }
        checkSeconds = Math.max(2, Math.min(60, checkSeconds));
        menuOpacity = Math.max(20, Math.min(100, menuOpacity));
        width = Math.max(140, Math.min(400, width));
        scale = Math.max(0.5f, Math.min(2.0f, scale));
        maxLines = Math.max(3, Math.min(30, maxLines));
        bgOpacity = Math.max(0, Math.min(100, bgOpacity));
        fadeSeconds = Math.max(5, Math.min(600, fadeSeconds));
        x = Math.max(0f, Math.min(1f, x));
        y = Math.max(0f, Math.min(1f, y));
    }

    public static String normalizeChannel(String s) {
        if (s == null) return "";
        s = s.trim().toLowerCase();
        int slash = s.lastIndexOf('/');               // auch komplette Links wie twitch.tv/emregk9
        if (slash >= 0) s = s.substring(slash + 1);
        return s.replaceAll("[^a-z0-9_]", "");
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception ignored) {
        }
    }
}
