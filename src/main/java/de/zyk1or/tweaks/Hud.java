package de.zyk1or.tweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Hud {
    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Zyk.cfg.modEnabled || mc.options.hudHidden || mc.player == null) return;
        int y = 8;
        if (Auction.running && Zyk.cfg.auctionCard) {
            card(c, y, "Auktion  " + Auction.left() / 1000 + "s",
                    Auction.leader == null ? "Ab " + Chat.money(Auction.minBid()) : Auction.leader + ": " + Chat.money(Auction.leaderBid),
                    "/pay " + Zyk.myName() + " <Betrag>");
            c.drawItem(Auction.item, 136, y + 6);
            y += 46;
        }
        if (Giveaway.state == Giveaway.State.COLLECTING) {
            card(c, y, "Giveaway  " + Math.max(0, (Giveaway.end - System.currentTimeMillis()) / 1000) + "s",
                    Giveaway.prizeText() + " | " + Giveaway.names.size() + " dabei",
                    "/msg " + Zyk.myName() + " " + Zyk.cfg.codeword);
        }
    }

    private static void card(DrawContext c, int y, String a, String b, String d) {
        int w = Math.max(154, Math.max(Ui.width(b), Ui.width(d)) + 14);
        Ui.rounded(c, 6, y, w, 42, Ui.theme().bgTop());
        Ui.draw(c, a, 12, y + 5, Ui.theme().accent());
        Ui.draw(c, b, 12, y + 17, 0xFFFFFFFF);
        Ui.draw(c, d, 12, y + 29, 0xFFBBBBBB);
    }
}
