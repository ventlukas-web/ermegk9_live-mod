package de.emregk9;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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

/** Skin von emregk9_live: wird beim Start von Mojang geladen, ist also immer sein aktueller Skin. */
public final class SkinView {
    private static final String UUID = "1ae9621140e84a9eb5edb8843301320a";
    private static java.awt.image.BufferedImage img;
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
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> {
                    try {
                        var im = javax.imageio.ImageIO.read(new ByteArrayInputStream(png));
                        if (im == null || im.getWidth() != 64) return;
                        img = im; texH = im.getHeight(); slim = sl; ready = true;
                    } catch (Throwable e) { System.err.println("[EmreGK9] Skin: " + e); }
                });
            } catch (Throwable e) { System.err.println("[EmreGK9] Skin nicht geladen: " + e); }
        }, "emregk9-skin");
        t.setDaemon(true);
        t.start();
    }

    private static HttpRequest req(String u) { return HttpRequest.newBuilder(URI.create(u)).timeout(Duration.ofSeconds(15)).build(); }

    private static void part(GuiGraphicsExtractor c, int x, int y, int s, int dx, int dy, int u, int v, int w, int h) {
        pixels(c, x + dx * s, y + dy * s, s, s, u, v, w, h);
    }

    /** Kopf mit zweiter Ebene, size x size Pixel. */
    public static void head(GuiGraphicsExtractor c, int x, int y, int size) {
        if (!ready) return;
        scaled(c, x, y, size, 8, 8);
        scaled(c, x, y, size, 40, 8);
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

    /** Ausschnitt des Skins als Rechtecke, gleiche Nachbarpixel zusammengefasst. */
    private static void pixels(GuiGraphicsExtractor c, int x, int y, int sx, int sy, int u, int v, int w, int h) {
        for (int j = 0; j < h; j++) for (int i = 0; i < w; ) {
            int col = img.getRGB(u + i, v + j), k = i + 1;
            while (k < w && img.getRGB(u + k, v + j) == col) k++;
            if ((col >>> 24) > 100) c.fill(x + i * sx, y + j * sy, x + k * sx, y + (j + 1) * sy, col | 0xFF000000);
            i = k;
        }
    }

    private static void scaled(GuiGraphicsExtractor c, int x, int y, int size, int u, int v) {
        c.pose().pushMatrix();
        c.pose().translate(x, y);
        c.pose().scale(size / 8f, size / 8f);
        pixels(c, 0, 0, 1, 1, u, v, 8, 8);
        c.pose().popMatrix();
    }
}
