package de.emregk9.tools;

import de.emregk9.core.Category;
import de.emregk9.core.Chat;
import de.emregk9.core.Feature;
import de.emregk9.core.Notify;
import net.minecraft.client.Minecraft;

/** Screenshot-Tool: sauberes Bild ohne HUD (Taste F9) oder mit HUD. Offene Menues werden vorher geschlossen. */
public class Screenshot extends Feature {
    private static int wait = -1;
    private static boolean hudBefore;

    public Screenshot() {
        super("screenshot", "Screenshot-Tool", "F9: Screenshot ohne HUD · /shot · /shot hud", Category.TOOLS, true);
        action("Screenshot ohne HUD", () -> take(true));
        action("Screenshot mit HUD", () -> take(false));
        action("Ordner öffnen", () -> {
            try { net.minecraft.util.Util.getPlatform().openFile(new java.io.File(Minecraft.getInstance().gameDirectory, "screenshots")); }
            catch (Throwable t) { Chat.info("Ordner konnte nicht geöffnet werden."); }
        });
    }

    @Override public boolean hasToggle() { return false; }

    public static void take(boolean clean) {
        Minecraft mc = Minecraft.getInstance();
        if (wait >= 0 || mc.level == null) return;
        mc.execute(() -> {
            if (mc.screen != null) mc.setScreen(null);
            hudBefore = mc.options.hideGui;
            if (clean) mc.options.hideGui = true;
            wait = 4;
        });
    }

    @Override
    public void tick(Minecraft mc) {
        if (wait > 0) { wait--; return; }
        if (wait != 0) return;
        wait = -1;
        try {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(), msg -> mc.execute(() -> {
                if (mc.gui != null) mc.gui.getChat().addMessage(msg);
            }));
            Notify.push("Screenshot", "Gespeichert im screenshots-Ordner");
        } catch (Throwable t) {
            Chat.info("Screenshot fehlgeschlagen: " + t.getClass().getSimpleName());
        }
        mc.options.hideGui = hudBefore;
    }
}
