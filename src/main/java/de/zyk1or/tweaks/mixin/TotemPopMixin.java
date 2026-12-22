package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(InGameOverlayRenderer.class)
public class TotemPopMixin {
    @ModifyArgs(method = "renderFloatingItem", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
    private void zyk$popSize(Args args) {
        if (!Zyk.cfg.modEnabled) return;
        float f = Zyk.cfg.totemPopShown ? Zyk.cfg.totemPopScale : 0f;
        for (int i = 0; i < 3; i++) args.set(i, (float) args.get(i) * f);
    }
}
