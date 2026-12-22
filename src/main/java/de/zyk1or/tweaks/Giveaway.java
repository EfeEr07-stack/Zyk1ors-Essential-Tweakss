package de.zyk1or.tweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Uuids;
import java.security.SecureRandom;
import java.util.*;

public class Giveaway {
    public enum State { IDLE, COLLECTING, ROLLING, DONE }
    public static State state = State.IDLE;
    public static ItemStack prize = ItemStack.EMPTY;
    public static boolean moneyMode = false, paidOut;
    public static long end, rollStart;
    public static final List<String> names = new ArrayList<>();
    public static final Map<String, SkinTextures> skins = new HashMap<>();
    public static int winner = -1;
    private static boolean showPending;

    public static String prizeText() {
        if (moneyMode) return Chat.money(Chat.parseMoney(Zyk.cfg.moneyPrize));
        return prize.isEmpty() ? "kein Item" : prize.getCount() + "x " + prize.getName().getString();
    }

    public static void start() {
        if (Zyk.cfg.codeword.isBlank()) { Zyk.msg("Codewort fehlt."); return; }
        if (moneyMode ? Chat.parseMoney(Zyk.cfg.moneyPrize) <= 0 : prize.isEmpty()) { Zyk.msg("Gewinn fehlt."); return; }
        names.clear(); skins.clear(); winner = -1; paidOut = false;
        state = State.COLLECTING;
        end = System.currentTimeMillis() + Zyk.cfg.giveawaySeconds * 1000L;
    }

    public static void message(String name, String text) {
        if (state != State.COLLECTING || System.currentTimeMillis() > end) return;
        if (!text.trim().equalsIgnoreCase(Zyk.cfg.codeword.trim()) || names.contains(name)) return;
        PlayerListEntry e = MinecraftClient.getInstance().getNetworkHandler().getPlayerListEntry(name);
        skins.put(name, e != null ? e.getSkinTextures() : DefaultSkinHelper.getSkinTextures(Uuids.getOfflinePlayerUuid(name)));
        names.add(name);
        Ui.sound("tick", 1.5f);
    }

    public static void draw() {
        if (state != State.COLLECTING) return;
        if (names.isEmpty()) { state = State.IDLE; Zyk.msg("Niemand hat mitgemacht."); return; }
        winner = new SecureRandom().nextInt(names.size());
        rollStart = 0; // startet erst, wenn die Animation sichtbar ist
        state = State.ROLLING;
        showPending = true;
    }

    public static void finished() {
        state = State.DONE;
        Zyk.cfg.giveawaysDone++;
        Zyk.cfg.save();
        Ui.sound("win", 1f);
    }

    public static void tick() {
        if (state == State.COLLECTING && System.currentTimeMillis() >= end) draw();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (showPending && (mc.currentScreen == null || mc.currentScreen instanceof ZykScreen)) {
            showPending = false;
            mc.setScreen(new ZykScreen(ZykScreen.Page.GIVEAWAY));
        }
    }
}
