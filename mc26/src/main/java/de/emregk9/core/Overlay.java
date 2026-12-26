package de.emregk9.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Feature, das ueber das ganze Bild zeichnet (kein verschiebbares HUD), z. B. Low-HP-Warnung. */
public interface Overlay {
    void overlay(GuiGraphicsExtractor ctx, Minecraft mc);
}
