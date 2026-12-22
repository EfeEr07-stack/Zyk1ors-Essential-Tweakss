package de.zyk1or.tweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class Zyk implements ClientModInitializer {
    public static Config cfg;
    private static KeyBinding openKey;
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("zyk1or", "main"));

    @Override
    public void onInitializeClient() {
        cfg = Config.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.zyk1or.open",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) {
                if (!allowed()) msg("Diese Mod ist nur für Tier-3 Subs freigeschaltet.");
                else mc.setScreen(new ZykScreen());
            }
            if (mc.player == null) return;
            Auction.tick();
            Giveaway.tick();
            Effects.tick();
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> { if (!overlay) Chat.handle(message.getString()); });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> Chat.handle(message.getString()));
        HudElementRegistry.addLast(Identifier.of("zyk1or", "hud"), (ctx, tickCounter) -> Hud.render(ctx));
        WorldRenderEvents.AFTER_ENTITIES.register(Effects::render);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity) {
                Effects.attacked(entity.getId());
                if (player.getMainHandStack().isOf(Items.MACE) && player.fallDistance > 1.5f)
                    Effects.spawn(cfg.mace, entity.getEntityPos());
            }
            return ActionResult.PASS;
        });
    }

    public static boolean allowed() {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean anyName = false;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                Zyk.class.getResourceAsStream("/zyk1or_allowed.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                anyName = true;
                if (line.equalsIgnoreCase(mc.getSession().getUsername())) return true;
            }
        } catch (Exception e) { return false; }
        return !anyName;
    }

    public static void msg(String s) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.inGameHud.getChatHud().addMessage(Text.literal("§d[Zyk1or] §f" + s));
    }

    public static void command(String cmd) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.networkHandler.sendChatCommand(cmd);
    }

    public static String myName() { return MinecraftClient.getInstance().getSession().getUsername(); }

    public static String id(ItemStack s) { return Registries.ITEM.getId(s.getItem()).toString(); }

    public static boolean isProtected(ItemStack s) {
        return cfg.modEnabled && cfg.dropProtect && !s.isEmpty() && cfg.protectedItems.contains(id(s));
    }
}
