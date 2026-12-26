package de.emregk9.ui;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Screens sicher oeffnen – auch aus Befehlen heraus (dort schliesst sich sonst gleich danach der Chat darueber). */
public final class Screens {
    private static Function<Screen, Screen> pending;
    private static int delay;

    private Screens() {}

    /** Oeffnet den Screen; das aktuelle Menue (falls eins offen ist) wird zum Zurueck-Ziel. */
    public static void open(Function<Screen, Screen> make) {
        Minecraft mc = Minecraft.getInstance();
        Screen cur = de.emregk9.C.screen(mc);
        if (cur instanceof JScreen) { de.emregk9.C.setScreen(make.apply(cur)); return; }
        pending = make; delay = 2;
    }

    public static void tick(Minecraft mc) {
        if (pending == null) return;
        if (delay-- > 0) return;
        Function<Screen, Screen> p = pending;
        pending = null;
        Screen cur = de.emregk9.C.screen(mc);
        de.emregk9.C.setScreen(p.apply(cur instanceof net.minecraft.client.gui.screens.ChatScreen ? null : cur));
    }
}
