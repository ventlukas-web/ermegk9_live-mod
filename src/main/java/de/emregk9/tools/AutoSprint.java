package de.emregk9.tools;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.minecraft.client.MinecraftClient;

/** Sprintet beim Vorwaertslaufen automatisch (wie "Sprinten: Umschalten" in den Optionen). */
public class AutoSprint extends Feature {
    public AutoSprint() { super("sprint", "Auto-Sprint", "Sprintet automatisch, wenn du vorwärts läufst.", Category.TOOLS, false); }

    @Override
    public void tick(MinecraftClient mc) {
        if (mc.player != null && mc.currentScreen == null && mc.options.forwardKey.isPressed()
            && !mc.player.isSneaking() && !mc.player.isUsingItem()) mc.player.setSprinting(true);
    }
}
