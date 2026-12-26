package de.emregk9.core;

import de.emregk9.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Meldungen von EmreGK9 im eigenen Chat (nur fuer dich sichtbar) und oeffentliche Nachrichten. */
public final class Chat {
    private Chat() {}

    public static MutableComponent prefix() {
        Gfx.apply();
        return Component.literal("EmreGK9 ").withStyle(s -> s.withColor(Gfx.ACC1 & 0xFFFFFF).withBold(true))
            .append(Component.literal("» ").withStyle(s -> s.withColor(Gfx.ACC2 & 0xFFFFFF).withBold(false)));
    }

    public static void info(String msg) {
        info(Component.literal(msg).withStyle(s -> s.withColor(Gfx.TEXT & 0xFFFFFF)));
    }

    public static void info(Component msg) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player != null) mc.player.displayClientMessage(prefix().append(msg), false);
        });
    }

    public static void bar(String msg) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player != null) mc.player.displayClientMessage(Component.literal(msg).withStyle(s -> s.withColor(Gfx.ACC1 & 0xFFFFFF)), true);
        });
    }

    /** Oeffentlich in den Server-Chat schreiben. */
    public static void say(String msg) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player != null && mc.player.connection != null) mc.player.connection.sendChat(msg);
        });
    }

    /** Einen Server-Befehl senden (ohne /). */
    public static void command(String cmd) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player != null && mc.player.connection != null) mc.player.connection.sendCommand(cmd);
        });
    }
}
