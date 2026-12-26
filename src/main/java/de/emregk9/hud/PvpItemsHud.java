package de.emregk9.hud;

import de.emregk9.Gfx;
import de.emregk9.core.RowsHud;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Wie viele Totems, Goldaepfel, Perlen, Kristalle, Obsidian und Wurftraenke noch im Inventar sind. */
public class PvpItemsHud extends RowsHud {
    private static final String[] NAMES = {"Totems", "Goldäpfel", "Perlen", "Kristalle", "Obsidian", "Wurftränke"};
    private final int[] n = new int[NAMES.length];

    public PvpItemsHud() {
        super("pvpitems", "PvP-Items", "Zählt Totems, Goldäpfel, Perlen, Kristalle, Obsidian und Tränke.", false, 0.88f, 0.45f);
        bool("zero", "Auch 0 anzeigen", false);
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.player == null || mc.player.tickCount % 5 != 0) return;
        java.util.Arrays.fill(n, 0);
        var inv = mc.player.getInventory();
        for (int k = 0; k < inv.getContainerSize(); k++) {
            ItemStack s = inv.getItem(k);
            if (s.isEmpty()) continue;
            Item it = s.getItem();
            int j = it == Items.TOTEM_OF_UNDYING ? 0 : it == Items.GOLDEN_APPLE || it == Items.ENCHANTED_GOLDEN_APPLE ? 1
                : it == Items.ENDER_PEARL ? 2 : it == Items.END_CRYSTAL ? 3 : it == Items.OBSIDIAN ? 4 : it == Items.SPLASH_POTION ? 5 : -1;
            if (j >= 0) n[j] += s.getCount();
        }
    }

    @Override
    protected void rows(Minecraft mc, List<Row> out, boolean preview) {
        for (int k = 0; k < NAMES.length; k++)
            if (n[k] > 0 || preview || b("zero", false)) out.add(new Row(NAMES[k], String.valueOf(n[k]), k == 0 && n[k] == 0 ? Gfx.BAD : 0));
    }
}
