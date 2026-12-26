package de.emregk9.hud;

import de.emregk9.core.RowsHud;
import java.util.List;
import net.minecraft.client.Minecraft;

public class CoordsHud extends RowsHud {
    public CoordsHud() {
        super("coords", "Koordinaten", "XYZ, Blickrichtung und Biom.", true, 0.01f, 0.52f);
        bool("dir", "Richtung", true);
        bool("biome", "Biom", false);
        bool("nether", "Nether-Umrechnung", false);
        bool("hide", "Verstecken (Streamer-Schutz)", false);
    }

    @Override protected String title() { return null; }

    private static String dir(net.minecraft.core.Direction d) {
        return switch (d) {
            case NORTH -> "Norden (-Z)";
            case SOUTH -> "Süden (+Z)";
            case EAST -> "Osten (+X)";
            case WEST -> "Westen (-X)";
            default -> d.getSerializedName();
        };
    }

    @Override
    protected void rows(Minecraft mc, List<Row> out, boolean preview) {
        var p = mc.player;
        if (p == null) { if (preview) out.add(new Row("XYZ", "120 64 -340")); return; }
        boolean hide = b("hide", false);
        int x = (int) Math.floor(p.getX()), y = (int) Math.floor(p.getY()), z = (int) Math.floor(p.getZ());
        out.add(new Row("XYZ", hide ? "versteckt" : x + " " + y + " " + z));
        if (b("dir", true)) out.add(new Row("Blick", dir(p.getDirection())));
        if (b("nether", false) && !hide && mc.level != null) {
            boolean inNether = mc.level.dimension() == net.minecraft.world.level.Level.NETHER;
            out.add(new Row(inNether ? "Oberwelt" : "Nether", inNether ? (x * 8) + " " + (z * 8) : (x / 8) + " " + (z / 8)));
        }
        if (b("biome", false) && mc.level != null) {
            String b = mc.level.getBiome(p.blockPosition()).unwrapKey().map(k -> k.identifier().getPath()).orElse("?");
            out.add(new Row("Biom", b.replace('_', ' ')));
        }
    }
}
