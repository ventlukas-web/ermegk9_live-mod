package de.emregk9.hud;

import de.emregk9.core.RowsHud;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;

/** Klicks pro Sekunde, Combo und Entfernung des letzten Treffers. */
public class PvpHud extends RowsHud {
    private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private boolean wasL, wasR;
    private int combo, best;
    private long lastHit;
    private double reach = -1;

    public PvpHud() {
        super("pvp", "PvP-Anzeige", "CPS, Combo und Reichweite des letzten Treffers.", false, 0.01f, 0.60f);
        bool("cps", "CPS", true);
        bool("combo", "Combo", true);
        bool("reach", "Reichweite", true);
    }

    @Override
    public void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && player == MinecraftClient.getInstance().player && entity instanceof LivingEntity) {
                long now = System.currentTimeMillis();
                combo = now - lastHit > 2500 ? 1 : combo + 1;
                best = Math.max(best, combo);
                lastHit = now;
                Vec3d eye = player.getEyePos();
                Box bb = entity.getBoundingBox();
                reach = eye.distanceTo(new Vec3d(clamp(eye.x, bb.minX, bb.maxX), clamp(eye.y, bb.minY, bb.maxY), clamp(eye.z, bb.minZ, bb.maxZ)));
            }
            return ActionResult.PASS;
        });
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    @Override
    public void tick(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean play = mc.currentScreen == null;
        long win = mc.getWindow().getHandle();
        boolean l = play && GLFW.glfwGetMouseButton(win, 0) == GLFW.GLFW_PRESS, r = play && GLFW.glfwGetMouseButton(win, 1) == GLFW.GLFW_PRESS;
        if (l && !wasL) left.add(now);
        if (r && !wasR) right.add(now);
        wasL = l; wasR = r;
        while (!left.isEmpty() && now - left.peekFirst() > 1000) left.pollFirst();
        while (!right.isEmpty() && now - right.peekFirst() > 1000) right.pollFirst();
        if (now - lastHit > 2500) combo = 0;
    }

    @Override protected String title() { return null; }

    @Override
    protected void rows(MinecraftClient mc, List<Row> out, boolean preview) {
        if (b("cps", true)) out.add(new Row("CPS", left.size() + " | " + right.size()));
        if (b("combo", true)) out.add(new Row("Combo", combo + " (max " + best + ")"));
        if (b("reach", true)) out.add(new Row("Reichweite", reach < 0 ? "–" : String.format(Locale.GERMANY, "%.2f", reach)));
    }
}
