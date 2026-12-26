package de.emregk9;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Skin von emregk9_live: wird beim Start von Mojang geladen, ist also immer sein aktueller Skin. */
public final class SkinView {
    private static final String UUID = "1ae9621140e84a9eb5edb8843301320a";
    private static final Identifier TEX = Identifier.fromNamespaceAndPath(EmreClient.ID, "emre_skin");
    private static volatile boolean ready;
    private static boolean slim, started;
    private static int texH = 64;

    private SkinView() {}

    public static boolean ready() { return ready; }

    public static void load() {
        if (started) return;
        started = true;
        Thread t = new Thread(() -> {
            try {
                HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
                String profile = http.send(req("https://sessionserver.mojang.com/session/minecraft/profile/" + UUID),
                    HttpResponse.BodyHandlers.ofString()).body();
                String value = JsonParser.parseString(profile).getAsJsonObject().getAsJsonArray("properties").get(0)
                    .getAsJsonObject().get("value").getAsString();
                JsonObject skin = JsonParser.parseString(new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN");
                boolean sl = skin.has("metadata") && skin.getAsJsonObject("metadata").has("model")
                    && "slim".equals(skin.getAsJsonObject("metadata").get("model").getAsString());
                URI url = URI.create(skin.get("url").getAsString().replace("http://", "https://"));
                if (!"textures.minecraft.net".equals(url.getHost())) return;
                byte[] png = http.send(req(url.toString()), HttpResponse.BodyHandlers.ofByteArray()).body();
                de.emregk9.visual.EmreTotem.skinLoaded(png, sl);
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> {
                    try {
                        NativeImage img = NativeImage.read(new ByteArrayInputStream(png));
                        if (img.getWidth() != 64) { img.close(); return; }
                        texH = img.getHeight();
                        slim = sl;
                        mc.getTextureManager().register(TEX, new DynamicTexture(() -> "emregk9_live", img));
                        ready = true;
                    } catch (Throwable e) { System.err.println("[EmreGK9] Skin: " + e); }
                });
            } catch (Throwable e) { System.err.println("[EmreGK9] Skin nicht geladen: " + e); }
        }, "emregk9-skin");
        t.setDaemon(true);
        t.start();
    }

    private static HttpRequest req(String u) { return HttpRequest.newBuilder(URI.create(u)).timeout(Duration.ofSeconds(15)).build(); }

    private static void part(GuiGraphicsExtractor c, int x, int y, int s, int dx, int dy, int u, int v, int w, int h) {
        c.blit(RenderPipelines.GUI_TEXTURED, TEX, x + dx * s, y + dy * s, (float) u, (float) v, w * s, h * s, w, h, 64, texH);
    }

    /** Kopf mit zweiter Ebene, size x size Pixel. */
    public static void head(GuiGraphicsExtractor c, int x, int y, int size) {
        if (!ready) return;
        c.blit(RenderPipelines.GUI_TEXTURED, TEX, x, y, 8f, 8f, size, size, 8, 8, 64, texH);
        c.blit(RenderPipelines.GUI_TEXTURED, TEX, x, y, 40f, 8f, size, size, 8, 8, 64, texH);
    }

    /** Ganze Figur von vorne, 16*s breit und 32*s hoch. */
    public static void body(GuiGraphicsExtractor c, int x, int y, int s) {
        if (!ready) return;
        boolean full = texH == 64;
        int a = slim ? 3 : 4;
        part(c, x, y, s, 4, 20, 4, 20, 4, 12);
        part(c, x, y, s, 8, 20, full ? 20 : 4, full ? 52 : 20, 4, 12);
        part(c, x, y, s, 4, 8, 20, 20, 8, 12);
        part(c, x, y, s, 4 - a, 8, 44, 20, a, 12);
        part(c, x, y, s, 12, 8, full ? 36 : 44, full ? 52 : 20, a, 12);
        part(c, x, y, s, 4, 0, 8, 8, 8, 8);
        if (full) { // zweite Ebene
            part(c, x, y, s, 4, 20, 4, 36, 4, 12);
            part(c, x, y, s, 8, 20, 4, 52, 4, 12);
            part(c, x, y, s, 4, 8, 20, 36, 8, 12);
            part(c, x, y, s, 4 - a, 8, 44, 36, a, 12);
            part(c, x, y, s, 12, 8, 52, 52, a, 12);
        }
        part(c, x, y, s, 4, 0, 40, 8, 8, 8);
    }
}
