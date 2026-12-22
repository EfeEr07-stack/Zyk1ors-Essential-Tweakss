package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public class PlayerDropMixin {
    @Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
    private void zyk$drop(boolean all, CallbackInfoReturnable<Boolean> cir) {
        ClientPlayerEntity p = (ClientPlayerEntity) (Object) this;
        if (Zyk.isProtected(p.getMainHandStack()) || (Zyk.cfg.modEnabled && Zyk.cfg.dropProtect && Zyk.cfg.hotbarLock))
            cir.setReturnValue(false);
    }
}
