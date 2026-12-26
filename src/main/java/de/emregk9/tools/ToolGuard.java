package de.emregk9.tools;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.core.Notify;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Verhindert Abbauen, wenn dein Werkzeug fast kaputt ist. */
public class ToolGuard extends Feature {
    private long warned;

    public ToolGuard() {
        super("toolguard", "Werkzeug-Schutz", "Stoppt das Abbauen kurz bevor dein Werkzeug kaputtgeht.", Category.TOOLS, false);
        ints("left", "Stopp bei Rest-Haltbarkeit", 10, List.of(5, 10, 25, 50, 100), List.of("5", "10", "25", "50", "100"));
    }

    @Override
    public void init() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, dir) -> {
            if (!isOn() || !world.isClientSide() || player.isCreative()) return InteractionResult.PASS;
            ItemStack s = player.getMainHandItem();
            if (!s.isDamageableItem() || s.getMaxDamage() - s.getDamageValue() > i("left", 10)) return InteractionResult.PASS;
            long now = System.currentTimeMillis();
            if (now - warned > 3000) { warned = now; Notify.push("Werkzeug-Schutz", s.getHoverName().getString() + " ist fast kaputt", Gfx.BAD); }
            return InteractionResult.FAIL;
        });
    }
}
