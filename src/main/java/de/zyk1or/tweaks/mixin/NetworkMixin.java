package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Effects;
import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class NetworkMixin {
    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void zyk$status(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        Entity e = packet.getEntity(mc.world);
        if (e == null) return;
        if (packet.getStatus() == 35) Effects.spawn(Zyk.cfg.totem, e.getEntityPos());
        if (packet.getStatus() == 3 && Effects.recentlyAttacked(e.getId())) Effects.spawn(Zyk.cfg.kill, e.getEntityPos());
    }
}
