package de.emregk9.hud;

import de.emregk9.core.RowsHud;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.minecraft.client.Minecraft;

public class ClockHud extends RowsHud {
    private static final DateTimeFormatter SEC = DateTimeFormatter.ofPattern("HH:mm:ss"), MIN = DateTimeFormatter.ofPattern("HH:mm");

    public ClockHud() {
        super("clock", "Uhrzeit", "Echte Uhrzeit und optional die Ingame-Zeit.", false, 0.01f, 0.40f);
        bool("seconds", "Sekunden", true);
        bool("world", "Ingame-Zeit", false);
    }

    @Override protected String title() { return null; }

    @Override
    protected void rows(Minecraft mc, List<Row> out, boolean preview) {
        out.add(new Row("Uhrzeit", LocalTime.now().format(b("seconds", true) ? SEC : MIN)));
        if (b("world", false) && mc.level != null) {
            long t = (mc.level.getOverworldClockTime() / 1000 + 6) % 24, m = (mc.level.getOverworldClockTime() % 1000) * 60 / 1000;
            out.add(new Row("Welt", String.format(java.util.Locale.ROOT, "%02d:%02d", t, m)));
        }
    }
}
