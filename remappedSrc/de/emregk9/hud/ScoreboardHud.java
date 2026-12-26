package de.emregk9.hud;

import de.emregk9.Gfx;
import de.emregk9.core.HudFeature;
import de.emregk9.core.Ui;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;

/** Ersetzt das Server-Scoreboard durch eine Emre-Karte (verschiebbar, mit/ohne rote Zahlen). */
public class ScoreboardHud extends HudFeature {
    private Component title;
    private final List<Component> names = new ArrayList<>();
    private final List<String> nums = new ArrayList<>();

    public ScoreboardHud() {
        super("scoreboard", "Eigenes Scoreboard", "Server-Scoreboard im Emre-Design, frei verschiebbar.", false, 0.82f, 0.35f);
        bool("numbers", "Zahlen zeigen", false);
        bool("titleGradient", "Titel im Verlauf", true);
    }

    @Override public boolean ownPass() { return true; }

    private boolean collect(Minecraft mc, boolean preview) {
        names.clear(); nums.clear(); title = null;
        if (mc.level != null) {
            var sb = mc.level.getScoreboard();
            Objective obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
            if (obj != null) {
                title = obj.getDisplayName();
                List<PlayerScoreEntry> es = new ArrayList<>();
                for (PlayerScoreEntry e : sb.listPlayerScores(obj)) if (!e.isHidden()) es.add(e);
                es.sort(Comparator.comparingInt(PlayerScoreEntry::value).reversed().thenComparing(PlayerScoreEntry::owner));
                for (int i = 0; i < Math.min(15, es.size()); i++) {
                    PlayerScoreEntry e = es.get(i);
                    names.add(PlayerTeam.formatNameForTeam(sb.getPlayersTeam(e.owner()), e.ownerName()));
                    nums.add(String.valueOf(e.value()));
                }
                return true;
            }
        }
        if (!preview) return false;
        title = Component.literal("HugoSMP");
        for (int i = 1; i <= 4; i++) { names.add(Component.literal("Beispiel-Zeile " + i)); nums.add(String.valueOf(i * 10)); }
        return true;
    }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) {
        if (!collect(mc, preview)) return null;
        boolean nb = b("numbers", false);
        int w = tr.width(title);
        for (int i = 0; i < names.size(); i++) w = Math.max(w, tr.width(names.get(i)) + (nb ? 10 + tr.width(nums.get(i)) : 0));
        return new int[]{w + 16, 18 + names.size() * 10 + 5};
    }

    @Override
    protected void paint(GuiGraphics ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        String ts = title.getString();
        if (b("titleGradient", true)) Ui.gradient(ctx, tr, ts, (w - tr.width(ts)) / 2, 5);
        else ctx.drawString(tr, title, (w - tr.width(title)) / 2, 5, Gfx.TEXT);
        Gfx.hgrad(ctx, 6, 15, w - 4, 16, Gfx.alpha(Gfx.ACC1, 0xB0), Gfx.alpha(Gfx.ACC2, 0x20));
        int y = 19;
        boolean nb = b("numbers", false);
        for (int i = 0; i < names.size(); i++) {
            ctx.drawString(tr, names.get(i), 8, y, Gfx.TEXT);
            if (nb) ctx.drawString(tr, nums.get(i), w - 5 - tr.width(nums.get(i)), y, Gfx.ACC2);
            y += 10;
        }
    }
}
