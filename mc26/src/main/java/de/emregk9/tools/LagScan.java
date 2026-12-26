package de.emregk9.tools;

import de.emregk9.core.Chat;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Sucht den Verursacher von Rucklern in allen installierten Mods: schaut 10 Sekunden lang alle paar Millisekunden nach,
 * welcher Code gerade das Bild aufhaelt, und ordnet ihn der jeweiligen Mod zu. Es wird nichts veraendert oder verschickt.
 */
public final class LagScan {
    private static final Pattern MIXIN = Pattern.compile("^(?:handler|redirect|modify\\w*|wrap\\w*|constant|localvar|expression)\\$[a-z0-9]{6}\\$([a-zA-Z0-9_-]+)\\$");
    private static final int SECONDS = 10;
    private static volatile boolean running;
    private static Map<String, String> packages;   // "de/emregk9/ui" -> Mod-Name

    private LagScan() {}

    private static String owner(ModContainer m) {
        ModContainer top = m;
        while (top.getContainingMod().isPresent()) top = top.getContainingMod().get();
        return top.getMetadata().getName();
    }

    private static Map<String, String> packages() {
        if (packages != null) return packages;
        Map<String, String> map = new HashMap<>();
        for (ModContainer m : FabricLoader.getInstance().getAllMods()) {
            String id = m.getMetadata().getId();
            if (id.equals("minecraft") || id.equals("java") || id.equals("fabricloader") || id.startsWith("mixinextras") || id.startsWith("fabric-")) continue; // Fabric reicht nur durch
            String name = owner(m);
            for (Path root : m.getRootPaths()) {
                try (Stream<Path> w = Files.walk(root)) {
                    w.filter(f -> f.toString().endsWith(".class")).forEach(f -> {
                        String r = root.relativize(f).toString().replace('\\', '/');
                        int i = r.lastIndexOf('/');
                        if (i > 0) map.putIfAbsent(r.substring(0, i), name);
                    });
                } catch (Throwable ignored) {}
            }
        }
        packages = map;
        return map;
    }

    /** Mod, zu der dieser Aufruf gehoert, sonst null (Minecraft, Java, Bibliotheken). */
    private static String modOf(StackTraceElement e, Map<String, String> pk) {
        Matcher m = MIXIN.matcher(e.getMethodName());
        if (m.find()) {
            var c = FabricLoader.getInstance().getModContainer(m.group(1));
            if (c.isPresent() && !m.group(1).equals("minecraft") && !m.group(1).startsWith("fabric")) return owner(c.get());
        }
        String c = e.getClassName();
        int i = c.lastIndexOf('.');
        return i < 0 ? null : pk.get(c.substring(0, i).replace('.', '/'));
    }

    private static boolean idle(StackTraceElement[] st) {
        for (int i = 0; i < Math.min(4, st.length); i++) {
            String m = st[i].getMethodName();
            if (m.contains("SwapBuffers") || m.contains("WaitEvents") || m.equals("park") || m.equals("parkNanos") || m.startsWith("sleep") || m.equals("wait0")
                || m.contains("ClientWaitSync") || m.contains("WaitForFences") || m.contains("QueuePresent") || m.contains("AcquireNextImage")) return true;
        }
        return false;
    }

    private static long gcMs() {
        long t = 0;
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) t += Math.max(0, b.getCollectionTime());
        return t;
    }

    /** Im Render-Thread aufrufen. */
    public static void start() {
        if (running) { Chat.info("Die Mod-Suche läuft schon."); return; }
        running = true;
        Thread game = Thread.currentThread();
        Chat.info("Durchsuche alle Mods. Spiel " + SECONDS + " Sekunden normal weiter, am besten dort, wo es laggt …");
        Thread t = new Thread(() -> {
            try { scan(game); } catch (Throwable e) { Chat.info("Mod-Suche abgebrochen: " + e); } finally { running = false; }
        }, "emregk9-lagscan");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static void scan(Thread game) throws InterruptedException {
        Map<String, String> pk = packages();
        Map<String, Integer> hits = new HashMap<>();
        int all = 0, wait = 0, vanilla = 0;
        long gc = gcMs(), t0 = System.nanoTime(), end = t0 + SECONDS * 1_000_000_000L;
        while (System.nanoTime() < end) {
            StackTraceElement[] st = game.getStackTrace();
            all++;
            if (idle(st)) wait++;
            else {
                String mod = null;
                for (int i = 0; i < Math.min(24, st.length); i++) if ((mod = modOf(st[i], pk)) != null) break; // nur nah am laufenden Code
                if (mod == null) vanilla++; else hits.merge(mod, 1, Integer::sum);
            }
            Thread.sleep(6);
        }
        gc = gcMs() - gc;
        List<Map.Entry<String, Integer>> l = new ArrayList<>(hits.entrySet());
        l.sort((a, b) -> b.getValue() - a.getValue());
        long mods = FabricLoader.getInstance().getAllMods().stream()
            .filter(m -> m.getContainingMod().isEmpty() && !m.getMetadata().getType().equals("builtin")).count();
        Chat.info("Ergebnis über " + mods + " Mods (Anteil an der Rechenzeit pro Bild, geschätzt):");
        int shown = 0;
        for (var e : l) {
            double pc = 100.0 * e.getValue() / Math.max(1, all);
            if (pc < 0.5 || shown++ >= 8) break;
            Chat.info(String.format(Locale.GERMANY, "%d. %s: %.1f %%", shown, e.getKey(), pc));
        }
        if (shown == 0) Chat.info("Keine Mod fällt auf.");
        double van = 100.0 * vanilla / Math.max(1, all), idle = 100.0 * wait / Math.max(1, all);
        Chat.info(String.format(Locale.GERMANY, "Minecraft selbst: %.1f %% · Warten auf Grafikkarte/FPS-Limit: %.1f %%", van, idle));

        List<String> tips = new ArrayList<>();
        for (var e : l) {
            double pc = 100.0 * e.getValue() / Math.max(1, all);
            if (pc < 15 || tips.size() >= 2) break;
            if (e.getKey().equals("Sodium") || e.getKey().equals("Iris")) {
                if (e.getKey().equals("Iris")) tips.add("Iris: Shader ausschalten oder ein leichteres Shaderpack nehmen.");
                continue;   // Sodium zeichnet die Welt, hoher Anteil ist normal
            }
            tips.add(e.getKey() + " braucht viel Zeit – testweise ohne diese Mod starten.");
        }
        if (gc > SECONDS * 50) tips.add("Der Arbeitsspeicher wird oft aufgeräumt (" + gc + " ms) – mehr RAM geben oder weniger Texturen laden.");
        if (idle > 60) tips.add("Der Prozessor hat Luft. Laggt es trotzdem, liegt es an Grafikkarte, Shadern, FPS-Limit oder am Server (Ping).");
        if (van > 60) tips.add("Vor allem Minecraft selbst rechnet – Sichtweite und Entity-Distanz senken.");
        if (!FabricLoader.getInstance().isModLoaded("sodium")) tips.add("Sodium ist nicht installiert, das bringt meistens am meisten FPS.");
        if (tips.isEmpty()) tips.add("Kein klarer Verursacher gefunden.");
        for (String x : tips) Chat.info("Tipp: " + x);
    }
}
