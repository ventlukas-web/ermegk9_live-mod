package de.emregk9.chat;

import de.emregk9.core.Category;
import de.emregk9.core.Chat;
import de.emregk9.core.Feature;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Sechs Tasten, die je einen Befehl oder eine Nachricht senden. Tasten: Optionen > Steuerung. */
public class CommandKeys extends Feature {
    private static final int N = 6;
    private final KeyBinding[] keys = new KeyBinding[N];

    public CommandKeys() {
        super("cmdkeys", "Autotext", "Text oder Befehl per Taste senden (Tasten: Optionen > Steuerung).", Category.CHAT, true);
        for (int k = 1; k <= N; k++) text("c" + k, "Text " + k, k == 1 ? "/home" : k == 2 ? "/spawn" : "");
    }

    /** Wird mit der Tasten-Kategorie aus EmreClient aufgerufen. */
    public void bind() {
        var cat = de.emregk9.C.category();
        for (int k = 0; k < N; k++) keys[k] = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.emregk9.cmd" + (k + 1), InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
    }

    @Override
    public void tick(MinecraftClient mc) {
        for (int k = 0; k < N; k++) {
            boolean pressed = false;
            while (keys[k] != null && keys[k].wasPressed()) pressed = true;
            if (!pressed || mc.currentScreen != null) continue;
            String c = s("c" + (k + 1), k == 0 ? "/home" : k == 1 ? "/spawn" : "").trim();
            if (c.length() > 1 && c.startsWith("/")) Chat.command(c.substring(1));
            else if (!c.isEmpty()) Chat.say(c);
        }
    }
}
