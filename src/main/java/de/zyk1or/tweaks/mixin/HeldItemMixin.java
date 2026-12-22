package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void zyk$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                            ItemStack item, float equip, MatrixStack m, OrderedRenderCommandQueue v, int light, CallbackInfo ci) {
        m.push();
        if (!Zyk.cfg.modEnabled || item.isEmpty()) return;
        float[] s = hand == Hand.MAIN_HAND ? Zyk.cfg.hand : Zyk.cfg.offhand;
        boolean right = (hand == Hand.MAIN_HAND) == (player.getMainArm() == Arm.RIGHT);
        float px = right ? 0.56f : -0.56f;
        m.translate(px + s[1] * 0.5f, -0.52f + s[2] * 0.5f, -0.72f + s[3] * 0.5f);
        m.scale(s[0], s[0], s[0]);
        m.translate(-px, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void zyk$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                           ItemStack item, float equip, MatrixStack m, OrderedRenderCommandQueue v, int light, CallbackInfo ci) {
        m.pop();
    }
}
