package de.emregk9.visual;

import de.emregk9.Gfx;
import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.core.Overlay;
import de.emregk9.core.Ui;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

import java.util.List;

/** Treffer-Marker, Treffer-Ton und Balken fuer die Schlag-Abklingzeit. Reine Anzeige. */
public class HitEffects extends Feature implements Overlay {
    private static final String[] IDS = {"entity.arrow.hit_player", "block.note_block.pling", "entity.experience_orb.pickup",
        "block.note_block.bell", "block.amethyst_block.chime", "entity.item.pickup"};
    private static final float[] PITCH = {1.35f, 1.8f, 1.4f, 1.6f, 1.5f, 1.2f};
    private long until;

    public HitEffects() {
        super("hits", "Treffer-Effekte", "Marker, Ton und Abklingzeit beim Schlagen.", Category.VISUALS, false);
        bool("marker", "Treffer-Marker", true);
        bool("sound", "Treffer-Ton", true);
        ints("tone", "Ton", 0, List.of(0, 1, 2, 3, 4, 5), List.of("Ding", "Pling", "Orb", "Glocke", "Amethyst", "Plop"));
        action("Ton testen", this::play);
        bool("cooldown", "Abklingzeit-Balken", true);
    }

    private void play() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        int n = Math.floorMod(i("tone", 0), IDS.length);
        SoundEvent ev = Registries.SOUND_EVENT.get(Identifier.of("minecraft", IDS[n]));
        if (ev != null) mc.player.playSound(ev, 0.8f, PITCH[n]);
    }

    @Override
    public void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (isOn() && world.isClient() && player == MinecraftClient.getInstance().player) {
                until = System.currentTimeMillis() + 260;
                if (b("sound", true)) play();
            }
            return ActionResult.PASS;
        });
    }

    @Override
    public void overlay(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.currentScreen != null) return;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        long left = until - System.currentTimeMillis();
        if (b("marker", true) && left > 0) {
            int col = Gfx.alpha(Gfx.ACC2, Math.max(40, (int) (255 * left / 260)));
            for (int d = 4; d <= 8; d++) {
                ctx.fill(cx - d, cy - d, cx - d + 1, cy - d + 1, col);
                ctx.fill(cx + d, cy - d, cx + d + 1, cy - d + 1, col);
                ctx.fill(cx - d, cy + d, cx - d + 1, cy + d + 1, col);
                ctx.fill(cx + d, cy + d, cx + d + 1, cy + d + 1, col);
            }
        }
        if (b("cooldown", true)) {
            float p = mc.player.getAttackCooldownProgress(0f);
            if (p < 0.999f) Ui.bar(ctx, cx - 13, cy + 12, 26, 3, p);
        }
    }
}
