package de.emregk9.visual;

import de.emregk9.EmreClient;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Zoom, solange die Taste gehalten wird. */
public class Zoom extends Feature {
    private int before = -1;

    public Zoom() {
        super("zoom", "Zoom", "Taste C halten zum Heranzoomen.", Category.VISUALS, true);
        ints("fov", "Stärke", 30, List.of(50, 40, 30), List.of("Leicht", "Mittel", "Stark"));
    }

    @Override
    public void tick(Minecraft mc) {
        boolean held = EmreClient.zoomKey != null && EmreClient.zoomKey.isDown() && de.emregk9.C.screen(mc) == null && mc.player != null;
        if (held && before < 0) { before = mc.options.fov().get(); mc.options.fov().set(Math.min(before, i("fov", 30))); }
        else if (!held) onDisable();
    }

    @Override
    public void onDisable() {
        if (before < 0) return;
        Minecraft.getInstance().options.fov().set(before);
        before = -1;
    }
}
