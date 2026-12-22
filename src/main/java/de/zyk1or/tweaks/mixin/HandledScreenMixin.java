package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Ui;
import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(HandledScreen.class)
public class HandledScreenMixin {
    @Shadow @Final protected ScreenHandler handler;

    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"), cancellable = true)
    private void zyk$protect(Slot slot, int slotId, int button, SlotActionType type, CallbackInfo ci) {
        boolean throwSlot = type == SlotActionType.THROW && slot != null && Zyk.isProtected(slot.getStack());
        boolean outside = slotId == -999 && type == SlotActionType.PICKUP && Zyk.isProtected(handler.getCursorStack());
        if (throwSlot || outside) ci.cancel();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void zyk$count(DrawContext c, int mx, int my, float delta, CallbackInfo ci) {
        if (!Zyk.cfg.modEnabled || !Zyk.cfg.counter) return;
        Map<String, ItemStack> icon = new LinkedHashMap<>();
        Map<String, Integer> sum = new LinkedHashMap<>();
        int own = handler.slots.size() - 36; // nur das obere Inventar (Kiste / Invsee)
        for (int i = 0; i < (own > 9 ? own : handler.slots.size()); i++) {
            ItemStack s = handler.slots.get(i).getStack();
            if (s.isEmpty() || !Zyk.cfg.counted.contains(Zyk.id(s))) continue;
            icon.putIfAbsent(Zyk.id(s), s);
            sum.merge(Zyk.id(s), s.getCount(), Integer::sum);
        }
        int y = 6;
        for (var e : sum.entrySet()) {
            c.drawItem(icon.get(e.getKey()), 6, y);
            Ui.draw(c, "x" + e.getValue(), 26, y + 4, 0xFFFFFFFF);
            y += 18;
        }
    }
}
