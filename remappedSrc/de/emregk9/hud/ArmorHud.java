package de.emregk9.hud;

import de.emregk9.Gfx;
import de.emregk9.core.HudFeature;
import de.emregk9.core.Notify;
import de.emregk9.core.Ui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ruestung + Hand mit Haltbarkeit als Balken. Warnt, wenn ein Teil fast kaputt ist. */
public class ArmorHud extends HudFeature {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    private static final String[] NAMES = {"Helm", "Brustplatte", "Hose", "Schuhe", "Hand"};
    private final boolean[] warned = new boolean[SLOTS.length];

    public ArmorHud() {
        super("armor", "Armor HUD", "Rüstung und Item in der Hand mit Haltbarkeit.", false, 0.88f, 0.70f);
        bool("hand", "Item in der Hand", true);
        bool("warn", "Warnung bei wenig Haltbarkeit", true);
        ints("warnPct", "Warnen ab", 10, List.of(5, 10, 15, 20, 30), List.of("5 %", "10 %", "15 %", "20 %", "30 %"));
    }

    private List<ItemStack> stacks(Minecraft mc, boolean preview) {
        List<ItemStack> l = new ArrayList<>();
        if (mc.player == null) {
            if (preview) { l.add(new ItemStack(Items.DIAMOND_HELMET)); l.add(new ItemStack(Items.DIAMOND_CHESTPLATE)); }
            return l;
        }
        for (int i = 0; i < SLOTS.length; i++) {
            if (i == 4 && !b("hand", true)) continue;
            ItemStack is = mc.player.getItemBySlot(SLOTS[i]);
            if (!is.isEmpty()) l.add(is);
        }
        if (l.isEmpty() && preview) l.add(new ItemStack(Items.DIAMOND_HELMET));
        return l;
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.player == null || !b("warn", true)) return;
        int lim = i("warnPct", 10);
        for (int i = 0; i < 4; i++) {
            ItemStack is = mc.player.getItemBySlot(SLOTS[i]);
            if (is.isEmpty() || !is.isDamageableItem()) { warned[i] = false; continue; }
            int pct = Math.round(100f * (is.getMaxDamage() - is.getDamageValue()) / Math.max(1, is.getMaxDamage()));
            if (pct > lim) { warned[i] = false; continue; }
            if (warned[i]) continue;
            warned[i] = true;
            Notify.push("Rüstung fast kaputt", NAMES[i] + ": noch " + pct + " %", Gfx.BAD);
        }
    }

    @Override
    protected int[] size(Minecraft mc, Font tr, boolean preview) {
        int n = stacks(mc, preview).size();
        return n == 0 ? null : new int[]{104, n * 19 + 6};
    }

    @Override
    protected void paint(GuiGraphics ctx, Minecraft mc, Font tr, int w, int h, boolean preview) {
        int y = 4;
        for (ItemStack is : stacks(mc, preview)) {
            ctx.renderItem(is, 7, y);
            if (is.isDamageableItem()) {
                int left = is.getMaxDamage() - is.getDamageValue();
                float f = left / (float) Math.max(1, is.getMaxDamage());
                String t = Math.round(f * 100) + " %";
                ctx.drawString(tr, t, 28, y + 1, f < 0.15f ? Gfx.BAD : Gfx.TEXT);
                ctx.drawString(tr, String.valueOf(left), w - 6 - tr.width(String.valueOf(left)), y + 1, Gfx.MUTED, false);
                Ui.bar(ctx, 28, y + 12, w - 34, 2, f);
            } else if (is.getCount() > 1) {
                ctx.drawString(tr, "x" + is.getCount(), 28, y + 5, Gfx.TEXT);
            }
            y += 19;
        }
    }
}
