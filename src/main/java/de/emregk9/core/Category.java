package de.emregk9.core;

/** Bereiche im EmreGK9-Menue. */
public enum Category {
    CHAT("Chat"),
    HUD("HUD"),
    VISUALS("Visuals"),
    STREAM("Stream"),
    TOOLS("Tools"),
    MUSIC("Musik"),
    SERVER("Server"),
    COMMANDS("Commands"),
    THEMES("Themes");

    public final String label;

    Category(String label) { this.label = label; }
}
