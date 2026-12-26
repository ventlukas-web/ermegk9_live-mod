package de.emregk9.mixin;

import de.emregk9.hud.TotemPops;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entity-Status 35 = Totem ausgeloest. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class TotemPopMixin {
    @Inject(method = "onEntityStatus", at = @At("TAIL"), require = 0)
    private void emre$pop(EntityStatusS2CPacket packet, CallbackInfo ci) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (packet.getStatus() == 35 && mc.world != null && packet.getEntity(mc.world) instanceof PlayerEntity p) TotemPops.pop(p);
        } catch (Throwable ignored) {}
    }
}
