package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void zyk$before(ItemEntityRenderState state, MatrixStack m, OrderedRenderCommandQueue v, CameraRenderState camera, CallbackInfo ci) {
        m.push();
        float s = Zyk.cfg.modEnabled ? Zyk.cfg.droppedScale : 1f;
        m.scale(s, s, s);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void zyk$after(ItemEntityRenderState state, MatrixStack m, OrderedRenderCommandQueue v, CameraRenderState camera, CallbackInfo ci) {
        m.pop();
    }
}
