package de.emregk9.music;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.HudFeature;
import de.emregk9.core.Setting;
import de.emregk9.core.Store;
import de.emregk9.core.Ui;
import de.emregk9.tools.Timers;
import de.emregk9.ui.MusicScreen;
import de.emregk9.ui.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Spotify-Playlist ingame: Playlist-Fenster (Taste/Befehl) + kleines "Jetzt läuft"-HUD. */
public class MusicFeature extends HudFeature {
    private long nextPoll;

    public MusicFeature() {
        super("music", "Musik", "Spotify oder Apple Music ingame steuern · /musik", Category.MUSIC, false, 0.38f, 0.88f);
        ints("source", "Dienst", 1, java.util.List.of(1, 2), java.util.List.of("Spotify", "Apple Music"));
        action("Musik-Fenster öffnen", () -> Screens.open(MusicScreen::new));
        action("Verbinden / App öffnen", Music::connect);
        action("Play / Pause", Music::toggle);
        action("Nächstes Lied", Music::next);
        action("Vorheriges Lied", Music::previous);
        action("Leiser", () -> Music.volume(-10));
        action("Lauter", () -> Music.volume(10));
        custom(Setting.text("Spotify: Client-ID", Spotify::clientId, v -> Store.put("music", "clientId", v.trim())));
        action("Spotify abmelden", Spotify::logout);
    }

    @Override
    public void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (Music.connected() && now >= nextPoll) { nextPoll = now + (Music.apple() ? 2000 : 5000); Music.pollAsync(); }
    }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) {
        if (Music.nowTitle().isEmpty() && !preview) return null;
        return new int[]{170, 36};
    }

    @Override
    protected void paint(GuiGraphicsExtractor ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        String t = Music.nowTitle().isEmpty() ? "Lied" : Music.nowTitle(), a = Music.nowArtist().isEmpty() ? "Künstler" : Music.nowArtist();
        ctx.text(tr, (Music.playing() ? "▶ " : "❚❚ ") + tr.plainSubstrByWidth(t, w - 26), 8, 5, Gfx.TEXT);
        ctx.text(tr, tr.plainSubstrByWidth(a, w - 16), 8, 16, Gfx.MUTED, false);
        long d = Math.max(1, Music.duration()), p = Music.progressNow();
        Ui.bar(ctx, 8, 28, w - 50, 2, p / (float) d);
        String time = Timers.fmtSec(p / 1000);
        ctx.text(tr, time, w - 6 - tr.width(time), 25, Gfx.MUTED, false);
    }
}
