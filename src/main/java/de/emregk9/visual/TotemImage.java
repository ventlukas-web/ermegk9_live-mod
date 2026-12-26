package de.emregk9.visual;

import java.awt.image.BufferedImage;

/** Baut aus einem Minecraft-Skin (64x64 oder 64x32) die Totem-Textur: 32x32, die Figur von vorne. */
public final class TotemImage {
    private TotemImage() {}

    public static BufferedImage build(BufferedImage skin, boolean slim) {
        BufferedImage o = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        boolean full = skin.getHeight() >= 64;
        int a = slim ? 3 : 4;
        part(skin, o, 4, 20, 4, 20, 4, 12, true);
        part(skin, o, full ? 20 : 4, full ? 52 : 20, 8, 20, 4, 12, true);
        part(skin, o, 20, 20, 4, 8, 8, 12, true);
        part(skin, o, 44, 20, 4 - a, 8, a, 12, true);
        part(skin, o, full ? 36 : 44, full ? 52 : 20, 12, 8, a, 12, true);
        part(skin, o, 8, 8, 4, 0, 8, 8, true);
        if (full) {
            part(skin, o, 4, 36, 4, 20, 4, 12, false);
            part(skin, o, 4, 52, 8, 20, 4, 12, false);
            part(skin, o, 20, 36, 4, 8, 8, 12, false);
            part(skin, o, 44, 36, 4 - a, 8, a, 12, false);
            part(skin, o, 52, 52, 12, 8, a, 12, false);
        }
        part(skin, o, 40, 8, 4, 0, 8, 8, false);
        return o;
    }

    private static void part(BufferedImage s, BufferedImage o, int u, int v, int x, int y, int w, int h, boolean base) {
        for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) {
            int c = s.getRGB(u + i, v + j);
            if (base) c |= 0xFF000000;                 // Grundschicht ist im Spiel immer deckend
            else if ((c >>> 24) < 128) continue;
            o.setRGB(8 + x + i, y + j, c);
        }
    }
}
