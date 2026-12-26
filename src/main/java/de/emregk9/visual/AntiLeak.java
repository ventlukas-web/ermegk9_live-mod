package de.emregk9.visual;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Chat;
import de.emregk9.core.Feature;
import de.emregk9.core.Notify;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Anti-Leak fuer den Stream: zeigt Bloecke als Netherite-Block (eingebautes Resource-Pack, Zuschauer sehen keine Erze/Basen)
 * und blockiert eigene Nachrichten mit deinen Koordinaten, einer IP oder gesperrten Woertern.
 */
public class AntiLeak extends Feature {
    private static final String PACK = "anti_leak", ORES = "leak_ores";
    private static AntiLeak self;
    private Boolean f3Before;
    private static final Pattern IP = Pattern.compile("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b");
    private static final Pattern NUM = Pattern.compile("-?\\d{2,7}");

    public AntiLeak() {
        super("antileak", "Anti-Leak", "Versteckt Erze, Bedrock-Muster und Koordinaten im Stream.", Category.VISUALS, false);
        bool("blocks", "Blöcke verstecken", true);
        ints("mode", "Welche Blöcke", 0, List.of(0, 1), List.of("Erze & Bedrock", "Alle"));
        bool("coords", "Koordinaten in F3 aus", true);
        bool("huds", "Kompass & Wegpunkte aus", true);
        bool("chat", "Chat-Schutz", true);
        self = this;
        text("words", "Gesperrte Wörter (Komma)", "");
    }

    @Override
    public void init() {
        FabricLoader.getInstance().getModContainer("emregk9").ifPresent(c ->
            ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of("emregk9", PACK), c,
                Text.literal("EmreGK9 – Anti-Leak"), ResourcePackActivationType.NORMAL));
        FabricLoader.getInstance().getModContainer("emregk9").ifPresent(c ->
            ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of("emregk9", ORES), c,
                Text.literal("EmreGK9 – Anti-Leak (Erze)"), ResourcePackActivationType.NORMAL));
        ClientSendMessageEvents.ALLOW_CHAT.register(this::allow);
        ClientSendMessageEvents.ALLOW_COMMAND.register(cmd -> allow("/" + cmd));
    }

    @Override public void onEnable() { apply(true); }

    @Override public void onDisable() { apply(false); }

    private void apply(boolean on) {
        boolean blocks = on && b("blocks", true);
        pack(ORES, blocks && i("mode", 0) == 0);
        pack(PACK, blocks && i("mode", 0) == 1);
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options == null) return;
        var f3 = mc.options.getReducedDebugInfo();
        if (on && b("coords", true)) { if (f3Before == null) f3Before = f3.getValue(); f3.setValue(true); }
        else if (f3Before != null) { f3.setValue(f3Before); f3Before = null; }
    }

    /** Diese Anzeigen wuerden im Stream den Standort verraten. */
    public static boolean hides(String id) {
        return self != null && self.isOn() && self.b("huds", true) && (id.equals("compass") || id.equals("waypoints"));
    }

    @Override
    public void changed() { apply(isOn()); }

    private static String packId(String name, ResourcePackManager pm) {
        for (ResourcePackProfile p : pm.getProfiles()) if (p.getId().contains(name) && p.getId().contains("emregk9")) return p.getId();
        return null;
    }

    private static void pack(String name, boolean on) {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.execute(() -> {
            ResourcePackManager pm = mc.getResourcePackManager();
            String id = packId(name, pm);
            if (id == null) return;
            boolean is = pm.getEnabledIds().contains(id);
            if (is == on) return;
            List<String> en = new ArrayList<>(pm.getEnabledIds());
            if (on) en.add(id); else en.remove(id);
            pm.setEnabledProfiles(en);
            mc.options.refreshResourcePacks(pm);
        });
    }

    /** Grund, warum die Nachricht gesperrt wird, sonst null. */
    public String reason(String text) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String low = text.toLowerCase();
        for (String w : s("words", "").split(",")) {
            w = w.trim().toLowerCase();
            if (w.length() >= 2 && low.contains(w)) return "gesperrtes Wort \"" + w + "\"";
        }
        if (IP.matcher(text).find()) return "IP-Adresse";
        if (mc.player != null) {
            double px = mc.player.getX(), pz = mc.player.getZ();
            List<Integer> nums = new ArrayList<>();
            Matcher m = NUM.matcher(text);
            while (m.find()) { try { nums.add(Integer.parseInt(m.group())); } catch (Exception ignored) {} }
            for (int a : nums) {
                if (Math.abs(a) >= 50 && (Math.abs(a - px) <= 5 || Math.abs(a - pz) <= 5)) return "deine Koordinaten";
            }
        }
        return null;
    }

    private boolean allow(String text) {
        if (!isOn() || !b("chat", true)) return true;
        String why = reason(text);
        if (why == null) return true;
        Notify.push("Anti-Leak", "Blockiert: " + why, Gfx.BAD);
        Chat.info("Anti-Leak hat deine Nachricht blockiert (" + why + ").");
        return false;
    }
}
