package de.emregk9.mixin;

import de.emregk9.hud.TotemPops;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entity-Status 35 = Totem ausgeloest. */
@Mixin(ClientPacketListener.class)
public abstract class TotemPopMixin {
    @Inject(method = "handleEntityEvent", at = @At("TAIL"), require = 0)
    private void emre$pop(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (packet.getEventId() == 35 && mc.level != null && packet.getEntity(mc.level) instanceof Player p) TotemPops.pop(p);
        } catch (Throwable ignored) {}
    }
}
