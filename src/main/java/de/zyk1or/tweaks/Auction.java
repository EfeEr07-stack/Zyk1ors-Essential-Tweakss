package de.zyk1or.tweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import java.util.*;

public class Auction {
    public static ItemStack item = ItemStack.EMPTY;
    public static boolean running, ended;
    public static long end, total, leaderBid;
    public static String leader;
    public static final Map<String, Long> paid = new LinkedHashMap<>();
    public static final Set<String> refunded = new HashSet<>();
    private static boolean warned;
    private static long lastAd;

    public static void start() {
        if (item.isEmpty()) { Zyk.msg("Wähl zuerst ein Item aus."); return; }
        paid.clear(); refunded.clear();
        leader = null; leaderBid = 0; warned = false; ended = false; running = true;
        total = Zyk.cfg.auctionSeconds * 1000L;
        end = System.currentTimeMillis() + total;
    }

    public static long left() { return Math.max(0, end - System.currentTimeMillis()); }
    public static long minBid() { return leader == null ? Zyk.cfg.startBid : leaderBid + 1; }

    public static void payment(String name, long amount) {
        if (!running) return;
        if (left() == 0) { finish(); return; }
        long sum = paid.merge(name, amount, Long::sum);
        long bid = Zyk.cfg.stacking ? sum : amount;
        if (bid < minBid()) return;
        leader = name; leaderBid = bid;
        Ui.sound("tick", 1.2f);
        if (Zyk.cfg.antiSnipe && left() <= 3000) {
            end += Zyk.cfg.extendSeconds * 1000L;
            total = Math.max(total, left());
        }
    }

    public static void tick() {
        if (!running) return;
        if (!warned && !MinecraftClient.getInstance().player.getInventory().contains(item)) {
            warned = true;
            Zyk.msg("§cAchtung: Das Auktions-Item ist nicht mehr in deinem Inventar!");
        }
        if (left() == 0) finish();
    }

    public static void finish() {
        if (!running) return;
        running = false; ended = true;
        Zyk.cfg.auctionsDone++;
        if (leader != null) Zyk.cfg.earnings += leaderBid;
        Zyk.cfg.save();
        Ui.sound("win", 1f);
        Zyk.msg(leader == null ? "Auktion vorbei, kein gültiges Gebot." : "Auktion vorbei! " + leader + " gewinnt mit " + Chat.money(leaderBid));
    }

    /** Was muss diese Person zurückbekommen? */
    public static long owed(String name) {
        if (refunded.contains(name)) return 0;
        return paid.getOrDefault(name, 0L) - (name.equals(leader) ? leaderBid : 0);
    }

    public static void refund(String name) {
        long o = owed(name);
        if (running || o <= 0) return;
        refunded.add(name);
        Zyk.command("pay " + name + " " + o);
    }

    public static void advertise() {
        if (!running || System.currentTimeMillis() - lastAd < 15000) return;
        lastAd = System.currentTimeMillis();
        MinecraftClient.getInstance().player.networkHandler.sendChatMessage("Auktion: " + item.getName().getString()
                + " | ab " + Chat.money(minBid()) + " | mitmachen: /pay " + Zyk.myName() + " <Betrag>");
    }
}
