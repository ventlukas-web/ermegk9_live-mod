package de.emregk9.chat;

import com.mojang.blaze3d.platform.InputConstants;
import de.emregk9.core.Category;
import de.emregk9.core.Chat;
import de.emregk9.core.Feature;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Sechs Tasten, die je einen Befehl oder eine Nachricht senden. Tasten: Optionen > Steuerung. */
public class CommandKeys extends Feature {
    private static final int N = 6;
    private final KeyMapping[] keys = new KeyMapping[N];

    public CommandKeys() {
        super("cmdkeys", "Autotext", "Text oder Befehl per Taste senden (Tasten: Optionen > Steuerung).", Category.CHAT, true);
        for (int k = 1; k <= N; k++) text("c" + k, "Text " + k, k == 1 ? "/home" : k == 2 ? "/spawn" : "");
    }

    /** Wird mit der Tasten-Kategorie aus EmreClient aufgerufen. */
    public void bind(KeyMapping.Category cat) {
        for (int k = 0; k < N; k++) keys[k] = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.emregk9.cmd" + (k + 1), InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
    }

    @Override
    public void tick(Minecraft mc) {
        for (int k = 0; k < N; k++) {
            boolean pressed = false;
            while (keys[k] != null && keys[k].consumeClick()) pressed = true;
            if (!pressed || mc.screen != null) continue;
            String c = s("c" + (k + 1), k == 0 ? "/home" : k == 1 ? "/spawn" : "").trim();
            if (c.length() > 1 && c.startsWith("/")) Chat.command(c.substring(1));
            else if (!c.isEmpty()) Chat.say(c);
        }
    }
}
