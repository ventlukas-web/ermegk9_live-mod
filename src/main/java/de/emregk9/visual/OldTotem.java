package de.emregk9.visual;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Raeumt das Totem-Resource-Pack aus Version 1.0.0 weg, damit Totems wieder normal aussehen. */
public final class OldTotem {
    private static final String NAME = "EmreGK9-Totem", ID = "file/" + NAME;

    private OldTotem() {}

    private static Path dir() { return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(NAME); }

    public static void remove() {
        if (!Files.exists(dir())) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.execute(() -> {
            ResourcePackManager pm = mc.getResourcePackManager();
            pm.scanPacks();
            boolean is = pm.getEnabledIds().contains(ID);
            if (!is) { delete(); return; }
            List<String> en = new ArrayList<>(pm.getEnabledIds());
            en.remove(ID);
            pm.setEnabledProfiles(en);
            mc.options.refreshResourcePacks(pm);
            delete();
        });
    }

    /** Nur den eigenen, von Version 1.0.0 angelegten Ordner entfernen. */
    private static void delete() {
        try {
            Path d = dir();
            Files.deleteIfExists(d.resolve("assets/minecraft/textures/item/totem_of_undying.png"));
            for (String f : new String[]{"assets/minecraft/textures/item", "assets/minecraft/textures", "assets/minecraft", "assets", "pack.mcmeta", ""})
                Files.deleteIfExists(f.isEmpty() ? d : d.resolve(f));
        } catch (Throwable ignored) {}
    }
}
