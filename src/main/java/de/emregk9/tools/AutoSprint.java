package de.emregk9.tools;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.minecraft.client.Minecraft;

/** Sprintet beim Vorwaertslaufen automatisch (wie "Sprinten: Umschalten" in den Optionen). */
public class AutoSprint extends Feature {
    public AutoSprint() { super("sprint", "Auto-Sprint", "Sprintet automatisch, wenn du vorwärts läufst.", Category.TOOLS, false); }

    @Override
    public void tick(Minecraft mc) {
        if (mc.player != null && de.emregk9.C.screen(mc) == null && mc.options.keyUp.isDown()
            && !mc.player.isShiftKeyDown() && !mc.player.isUsingItem()) mc.player.setSprinting(true);
    }
}
