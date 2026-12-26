package de.emregk9.visual;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Das Totem der Unsterblichkeit sieht aus wie emregk9_live (eigenes kleines Resource-Pack, aus dem aktuellen Skin gebaut). */
public class EmreTotem extends Feature {
    private static final String NAME = "EmreGK9-Totem", ID = "file/" + NAME;
    private static EmreTotem self;

    public EmreTotem() {
        super("emretotem", "Emre-Totem", "Das Totem sieht aus wie emregk9_live, auch beim Auslösen.", Category.VISUALS, true);
        self = this;
    }

    @Override public boolean listed() { return false; }
    @Override public void onEnable() { apply(true, false); }
    @Override public void onDisable() { apply(false, false); }

    private static Path dir() { return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(NAME); }

    /** Vom Skin-Lader (eigener Thread): Textur bauen; nur bei neuem Skin wird neu geladen. */
    public static void skinLoaded(byte[] png, boolean slim) {
        try {
            BufferedImage skin = ImageIO.read(new ByteArrayInputStream(png));
            if (skin == null || skin.getWidth() != 64) return;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(TotemImage.build(skin, slim), "png", out);
            Path tex = dir().resolve("assets/minecraft/textures/item/totem_of_undying.png");
            Path meta = dir().resolve("pack.mcmeta");
            boolean same = Files.exists(meta) && Files.exists(tex) && Arrays.equals(Files.readAllBytes(tex), out.toByteArray());
            if (!same) {
                Files.createDirectories(tex.getParent());
                Files.write(tex, out.toByteArray());
                Files.writeString(meta, "{\"pack\":{\"description\":\"EmreGK9 Totem\",\"pack_format\":75,\"min_format\":75,\"max_format\":75}}");
            }
            if (self != null && self.isOn()) apply(true, !same);
        } catch (Throwable t) { System.err.println("[EmreGK9] Totem: " + t); }
    }

    private static void apply(boolean on, boolean reload) {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.execute(() -> {
            if (on && !Files.exists(dir().resolve("pack.mcmeta"))) return; // Skin noch nicht da
            ResourcePackManager pm = mc.getResourcePackManager();
            pm.scanPacks();
            boolean is = pm.getEnabledIds().contains(ID);
            if (is == on) { if (on && reload) mc.reloadResources(); return; }
            List<String> en = new ArrayList<>(pm.getEnabledIds());
            if (on) en.add(ID); else en.remove(ID);
            pm.setEnabledProfiles(en);
            mc.options.refreshResourcePacks(pm);
        });
    }
}
