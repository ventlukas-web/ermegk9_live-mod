package de.emregk9.hud;

import de.emregk9.Gfx;
import de.emregk9.core.RowsHud;
import java.util.List;
import net.minecraft.client.Minecraft;

public class FpsHud extends RowsHud {
    public FpsHud() {
        super("fps", "FPS", "Bilder pro Sekunde, optional Ping.", false, 0.01f, 0.46f);
        bool("ping", "Ping anzeigen", true);
    }

    @Override protected String title() { return null; }

    @Override
    protected void rows(Minecraft mc, List<Row> out, boolean preview) {
        int fps = mc.getFps();
        out.add(new Row("FPS", String.valueOf(fps), fps < 30 ? Gfx.BAD : 0));
        if (b("ping", true) && mc.getConnection() != null && mc.player != null) {
            var e = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (e != null) out.add(new Row("Ping", e.getLatency() + " ms", e.getLatency() > 150 ? Gfx.BAD : 0));
        }
    }
}
