package de.zyk1or.tweaks;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.util.*;
import java.util.function.*;

/** Ein Screen für alle Seiten. Elemente werden jedes Frame gezeichnet und merken sich ihre Klickfläche. */
public class ZykScreen extends Screen {
    public enum Page {
        HOME("Zyk1or's Essential Tweaks"), AUCTION("Auktion"), GIVEAWAY("Giveaway"), EFFECTS("Effects"),
        TOTEM("Totem Pop Größe"), HAND("Item in der Hand"), DROPPED("Gedroppte Items"), PROTECT("Drop Protection"),
        INVENTORY("Inventory Save"), COUNTER("Item-Zähler"), FONTS("Fonts"), DESIGN("Design"), STATS("Statistik"), PICK("Item wählen");
        final String title;
        Page(String t) { title = t; }
    }

    private interface Click { void at(double mx, double my); }
    private record Hit(int x, int y, int w, int h, Click click, boolean drag) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static final int W = 360, H = 232;
    private final List<Hit> hits = new ArrayList<>();
    private Page page, back = Page.HOME;
    private Consumer<ItemStack> picker;
    private Hit dragging;
    private String focus, invName = "kit";
    private Supplier<String> focusGet;
    private Consumer<String> focusSet;
    private int x, y, row, scroll, effectTab, handTab, reel = -1;
    private DrawContext g;
    private double mx, my;

    public ZykScreen() { this(Page.HOME); }
    public ZykScreen(Page p) { super(Text.literal("Zyk1or")); page = p; }

    private Config c() { return Zyk.cfg; }
    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) { }
    @Override public void removed() { c().save(); }

    private void go(Page p) { page = p; scroll = 0; focus = null; }
    private double sx(double v) { return (v - width / 2.0) / c().uiScale + width / 2.0; }
    private double sy(double v) { return (v - height / 2.0) / c().uiScale + height / 2.0; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        g = ctx; mx = sx(mouseX); my = sy(mouseY);
        hits.clear();
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(width / 2f, height / 2f);
        g.getMatrices().scale(c().uiScale, c().uiScale);
        g.getMatrices().translate(-width / 2f, -height / 2f);
        x = (width - W) / 2; y = (height - H) / 2;
        Ui.panel(g, x, y, W, H);
        Ui.center(g, page.title, x + W / 2, y + 12, Ui.theme().accent());
        row = y + 30 - scroll;
        switch (page) {
            case HOME -> home();
            case AUCTION -> auction();
            case GIVEAWAY -> giveaway();
            case EFFECTS -> effects();
            case TOTEM -> {
                toggle("Totem-Pop anzeigen", c().totemPopShown, () -> c().totemPopShown = !c().totemPopShown);
                slider("Größe", c().totemPopScale, 0.1f, 2f, v -> c().totemPopScale = v);
                button("Effekt in der Welt testen", () -> { Effects.spawn(c().totem, client.player.getEntityPos().add(client.player.getRotationVec(1).multiply(3, 0, 3))); close(); });
                button("Animation im Spiel testen", () -> { close(); client.gameRenderer.showFloatingItem(new ItemStack(net.minecraft.item.Items.TOTEM_OF_UNDYING)); });
            }
            case HAND -> {
                button("Hand: " + (handTab == 0 ? "Haupthand" : "Offhand"), () -> handTab ^= 1);
                float[] v = handTab == 0 ? c().hand : c().offhand;
                slider("Größe", v[0], 0.2f, 2f, n -> v[0] = n);
                slider("Horizontal", v[1], -1f, 1f, n -> v[1] = n);
                slider("Vertikal", v[2], -1f, 1f, n -> v[2] = n);
                slider("Tiefe", v[3], -1f, 1f, n -> v[3] = n);
                button("Zurücksetzen", () -> { v[0] = 1; v[1] = v[2] = v[3] = 0; });
            }
            case DROPPED -> slider("Größe am Boden", c().droppedScale, 0.25f, 4f, v -> c().droppedScale = v);
            case PROTECT -> protect();
            case INVENTORY -> inventory();
            case COUNTER -> {
                toggle("Zähler in Kisten/Invsee", c().counter, () -> c().counter = !c().counter);
                button("Item hinzufügen", () -> pick(s -> c().counted.add(Zyk.id(s))));
                for (String id : new ArrayList<>(c().counted)) button("✖ " + id.replace("minecraft:", ""), () -> c().counted.remove(id));
            }
            case FONTS -> {
                for (int i = 0; i < Ui.FONTS.length; i++) {
                    int n = i, old = c().font;
                    c().font = i; // Vorschau in der jeweiligen Schrift
                    button((old == n ? "» " : "") + Ui.FONTS[n] + "  -  AaBbÄÖ 123 $", () -> c().font = n);
                    c().font = old;
                }
            }
            case DESIGN -> {
                for (int i = 0; i < Ui.THEMES.length; i++) {
                    int n = i;
                    button((c().theme == n ? "» " : "") + Ui.THEMES[n].name(), () -> c().theme = n);
                }
                slider("GUI Größe", c().uiScale, 0.6f, 1.4f, v -> { if (dragging == null) c().uiScale = v; });
                slider("Klick-Lautstärke", c().volume, 0f, 1f, v -> c().volume = v);
                toggle("Animierte Partikel", c().particles, () -> c().particles = !c().particles);
            }
            case STATS -> {
                label(c().hideEarnings ? "Einnahmen: $ ••••••" : "Einnahmen: " + Chat.money(c().earnings));
                toggle("Einnahmen verstecken", c().hideEarnings, () -> c().hideEarnings = !c().hideEarnings);
                label("Auktionen: " + c().auctionsDone + "   Giveaways: " + c().giveawaysDone);
                toggle("Chat ins Log schreiben (Fehlersuche)", c().chatDebug, () -> c().chatDebug = !c().chatDebug);
            }
            case PICK -> pickGrid();
        }
        if (page != Page.HOME) small(x + 8, y + H - 20, 60, "< Zurück", () -> go(page == Page.PICK ? back : Page.HOME));
        g.getMatrices().popMatrix();
    }

    // ---------- Bausteine ----------
    private boolean visible(int h) { return row >= y + 28 && row + h <= y + H - 24; }

    private void box(int bx, int by, int bw, int bh, String text, Runnable run) {
        boolean hover = mx >= bx && mx < bx + bw && my >= by && my < by + bh;
        Ui.rounded(g, bx, by, bw, bh, hover ? (Ui.theme().accent() & 0x00FFFFFF) | 0x60000000 : Ui.theme().button());
        Ui.center(g, text, bx + bw / 2, by + (bh - 8) / 2, 0xFFFFFFFF);
        if (run != null) hits.add(new Hit(bx, by, bw, bh, (a, b) -> run.run(), false));
    }
    private void small(int bx, int by, int bw, String t, Runnable r) { box(bx, by, bw, 15, t, r); }
    private void button(String t, Runnable r) { if (visible(15)) box(x + 20, row, W - 40, 15, t, r); row += 18; }
    private void toggle(String t, boolean on, Runnable r) { button(t + ": " + (on ? "§aAN" : "§cAUS"), r); }
    private void label(String t) { if (visible(12)) Ui.center(g, t, x + W / 2, row + 2, 0xFFDDDDDD); row += 14; }

    private void slider(String name, float value, float min, float max, Consumer<Float> set) {
        if (visible(15)) {
            int bx = x + 20, bw = W - 40, by = row;
            Ui.rounded(g, bx, by, bw, 15, Ui.theme().button());
            int fill = (int) (MathHelper.clamp((value - min) / (max - min), 0, 1) * (bw - 4));
            g.fill(bx + 2 + Math.max(0, fill - 2), by + 1, bx + 4 + fill, by + 14, Ui.theme().accent());
            Ui.center(g, name + ": " + Math.round(value * 100) + "%", x + W / 2, by + 4, 0xFFFFFFFF);
            hits.add(new Hit(bx, by, bw, 15, (a, b) -> set.accept(min + (float) MathHelper.clamp((a - bx) / bw, 0, 1) * (max - min)), true));
        }
        row += 18;
    }

    private void field(String id, String name, Supplier<String> get, Consumer<String> set) {
        button(name + ": " + get.get() + (id.equals(focus) ? "_" : ""), () -> { focus = id; focusGet = get; focusSet = set; });
    }

    private void number(String id, String name, long value, LongConsumer set) {
        field(id, name, () -> String.valueOf(id.equals("bid") ? c().startBid : id.equals("at") ? c().auctionSeconds : id.equals("ext") ? c().extendSeconds : c().giveawaySeconds),
                s -> set.accept(s.isEmpty() ? 0 : Math.min(Chat.parseMoney(s), 1_000_000_000_000L)));
    }

    private void pick(Consumer<ItemStack> then) { back = page; picker = then; go(Page.PICK); }

    private void pickGrid() {
        var inv = client.player.getInventory().getMainStacks();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.get(i);
            int bx = x + 78 + (i % 9) * 23, by = y + 45 + (i / 9) * 23;
            box(bx, by, 21, 21, "", s.isEmpty() ? null : () -> { picker.accept(s.copy()); go(back); });
            if (!s.isEmpty()) { g.drawItem(s, bx + 2, by + 2); g.drawStackOverlay(textRenderer, s, bx + 2, by + 2); }
        }
    }

    // ---------- Seiten ----------
    private void home() {
        Object[][] tiles = {
            {Page.AUCTION, "gold_ingot"}, {Page.GIVEAWAY, "cake"}, {Page.EFFECTS, "blaze_powder"}, {Page.TOTEM, "totem_of_undying"},
            {Page.HAND, "netherite_sword"}, {Page.DROPPED, "emerald"}, {Page.PROTECT, "iron_door"}, {Page.INVENTORY, "chest"},
            {Page.COUNTER, "spyglass"}, {Page.FONTS, "writable_book"}, {Page.DESIGN, "pink_petals"}, {Page.STATS, "clock"}};
        String[] short_ = {"Auktion", "Giveaway", "Effects", "Totem Pop", "Hand-Item", "Dropped", "Drop Schutz", "Inventar", "Zähler", "Fonts", "Design", "Statistik"};
        for (int i = 0; i < tiles.length; i++) {
            Page p = (Page) tiles[i][0];
            int bx = x + 12 + (i % 4) * 85, by = y + 32 + (i / 4) * 56;
            box(bx, by, 81, 52, "", () -> go(p));
            var item = net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla((String) tiles[i][1]));
            g.drawItem(new ItemStack(item), bx + 32, by + 10);
            Ui.center(g, short_[i], bx + 40, by + 35, 0xFFFFFFFF);
        }
        small(x + W / 2 - 60, y + H - 20, 120, "Mod: " + (c().modEnabled ? "§aAN" : "§cAUS"), () -> c().modEnabled = !c().modEnabled);
    }

    private void auction() {
        if (!Auction.running && !Auction.ended) {
            button("Item: " + (Auction.item.isEmpty() ? "auswählen" : Auction.item.getName().getString()), () -> pick(s -> Auction.item = s));
            number("at", "Zeit (Sekunden)", c().auctionSeconds, v -> c().auctionSeconds = (int) Math.min(v, 86400));
            number("bid", "Startpreis $", c().startBid, v -> c().startBid = v);
            toggle("Stacking (Zahlungen addieren)", c().stacking, () -> c().stacking = !c().stacking);
            toggle("Anti-Snipe (letzte 3s)", c().antiSnipe, () -> c().antiSnipe = !c().antiSnipe);
            number("ext", "Verlängerung (Sekunden)", c().extendSeconds, v -> c().extendSeconds = (int) Math.min(v, 600));
            toggle("Auktions-Karte im HUD", c().auctionCard, () -> c().auctionCard = !c().auctionCard);
            button("§a▶ Auktion starten", Auction::start);
            return;
        }
        g.drawItem(Auction.item, x + 20, row);
        label(Auction.item.getName().getString() + "  |  " + (Auction.running ? Auction.left() / 1000 + "s" : "vorbei"));
        label((Auction.leader == null ? "Noch kein Gebot - ab " + Chat.money(Auction.minBid()) : "Führt: " + Auction.leader + " mit " + Chat.money(Auction.leaderBid)));
        label("Mitmachen: /pay " + Zyk.myName());
        if (Auction.running) {
            g.fill(x + 20, row, x + 20 + (int) ((W - 40) * Math.min(1f, Auction.left() / (float) Auction.total)), row + 3, Ui.theme().accent());
            row += 8;
        }
        for (var e : Auction.paid.entrySet()) {
            String n = e.getKey();
            long owed = Auction.owed(n);
            if (!Auction.running && owed > 0) button(n + ": " + Chat.money(e.getValue()) + "  [zurückzahlen " + Chat.money(owed) + "]", () -> Auction.refund(n));
            else label(n + ": " + Chat.money(e.getValue()) + (Auction.refunded.contains(n) ? " (zurückgezahlt)" : ""));
        }
        if (Auction.running) {
            small(x + 100, y + H - 20, 70, "Werben", Auction::advertise);
            small(x + 176, y + H - 20, 70, "§cBeenden", Auction::finish);
        } else {
            small(x + 176, y + H - 20, 80, "Neue Auktion", () -> { Auction.ended = false; Auction.item = ItemStack.EMPTY; });
            if (Auction.leader != null) small(x + 72, y + H - 20, 98, "/tpa Gewinner", () -> { Zyk.command("tpa " + Auction.leader); close(); });
        }
    }

    private void giveaway() {
        switch (Giveaway.state) {
            case IDLE -> {
                field("code", "Codewort", () -> c().codeword, s -> c().codeword = s);
                number("gt", "Zeit (Sekunden)", c().giveawaySeconds, v -> c().giveawaySeconds = (int) Math.min(v, 86400));
                button("Gewinn: " + (Giveaway.moneyMode ? "Geld" : "Item"), () -> Giveaway.moneyMode = !Giveaway.moneyMode);
                if (Giveaway.moneyMode) field("money", "Betrag $", () -> c().moneyPrize, s -> c().moneyPrize = s);
                else button("Item: " + Giveaway.prizeText(), () -> pick(s -> Giveaway.prize = s));
                button("§a▶ Giveaway starten", Giveaway::start);
            }
            case COLLECTING -> {
                label("/msg " + Zyk.myName() + " " + c().codeword);
                label(Giveaway.prizeText() + "  |  " + Math.max(0, (Giveaway.end - System.currentTimeMillis()) / 1000) + "s  |  " + Giveaway.names.size() + " dabei");
                for (int i = 0; i < Giveaway.names.size(); i++) {
                    String n = Giveaway.names.get(i);
                    if (visible(12)) {
                        Ui.draw(g, (i + 1) + ". " + n, x + 90, row + 2, 0xFFFFFFFF);
                        PlayerSkinDrawer.draw(g, Giveaway.skins.get(n), x + 250, row, 12);
                    }
                    row += 15;
                }
                small(x + 140, y + H - 20, 90, "Jetzt auslosen", Giveaway::draw);
            }
            default -> roll();
        }
    }

    private void roll() {
        int n = Giveaway.names.size();
        long now = System.currentTimeMillis();
        if (Giveaway.rollStart == 0) { Giveaway.rollStart = now; reel = -1; }
        float t = Giveaway.state == Giveaway.State.DONE ? 1f : Math.min(1f, (now - Giveaway.rollStart) / 7000f);
        int target = n * Math.max(3, 45 / n) + Giveaway.winner;
        double pos = target * (1 - Math.pow(1 - t, 4));
        int current = (int) Math.round(pos), cx = x + W / 2, cy = y + 100;
        if (Giveaway.state == Giveaway.State.ROLLING) {
            if (current != reel) { reel = current; Ui.sound("tick", 0.8f + t * 0.6f); }
            if (t >= 1f) Giveaway.finished();
        }
        Ui.center(g, t < 1 ? (t > 0.7f ? "Wer ist es ...?!" : "Wer ist es?") : "§l GEWONNEN! ", cx, y + 40, Ui.theme().accent());
        for (int k = -3; k <= 3; k++) {
            int i = Math.floorMod(current + k, n);
            int px = cx + (int) ((current + k - pos) * 46);
            int size = k == 0 ? 36 : 24;
            PlayerSkinDrawer.draw(g, Giveaway.skins.get(Giveaway.names.get(i)), px - size / 2, cy - size / 2, size);
        }
        Ui.border(g, cx - 22, cy - 22, 44, 44, Ui.theme().accent());
        Ui.center(g, Giveaway.names.get(Math.floorMod(current, n)), cx, cy + 30, 0xFFFFFFFF);
        if (t < 1) return;
        long age = now - Giveaway.rollStart - 7000;
        for (int i = 0; i < 70 && age < 3000; i++) { // Konfetti
            int px = x + 4 + (i * 73) % (W - 8), py = y + 4 + (int) ((i * 31 % 60 + age * (40 + i % 50) / 1000.0));
            if (py < y + H - 6) g.fill(px, py, px + 3, py + 3, 0xFF000000 | MathHelper.hsvToRgb((i % 12) / 12f, 0.7f, 1f));
        }
        Ui.center(g, "Gewinn: " + Giveaway.prizeText(), cx, cy + 46, 0xFFDDDDDD);
        String w = Giveaway.names.get(Giveaway.winner);
        small(x + 72, y + H - 20, 90, "/tpa " + (w.length() > 9 ? "Gewinner" : w), () -> { Zyk.command("tpa " + w); close(); });
        if (Giveaway.moneyMode && !Giveaway.paidOut)
            small(x + 168, y + H - 20, 90, "Geld auszahlen", () -> { Giveaway.paidOut = true; Zyk.command("pay " + w + " " + Chat.parseMoney(c().moneyPrize)); });
        small(x + 264, y + H - 20, 86, "Neues Giveaway", () -> Giveaway.state = Giveaway.State.IDLE);
    }

    private void effects() {
        String[] tabs = {"Totem Pop", "Kill", "Mace"};
        button("‹ " + tabs[effectTab] + " ›", () -> effectTab = (effectTab + 1) % 3);
        Config.Effect e = effectTab == 0 ? c().totem : effectTab == 1 ? c().kill : c().mace;
        toggle("Effekt aktiv", e.on, () -> e.on = !e.on);
        button("Art: " + Effects.TYPES[Math.floorMod(e.type, 3)], () -> e.type = (e.type + 1) % 3);
        slider("Größe", e.size, 0.3f, 3f, v -> e.size = v);
        slider("Dichte", e.density, 0.3f, 2f, v -> e.density = v);
        slider("Tempo", e.speed, 0.3f, 2.5f, v -> e.speed = v);
        slider("Farbton", e.hue, 0f, 1f, v -> e.hue = v);
        slider("Sättigung", e.sat, 0f, 1f, v -> e.sat = v);
        slider("Helligkeit", e.bri, 0.2f, 1f, v -> e.bri = v);
        if (visible(10)) g.fill(x + 20, row, x + W - 20, row + 10, 0xFF000000 | Effects.color(e));
        row += 14;
        button("Testen", () -> { Effects.spawn(e, client.player.getEntityPos().add(client.player.getRotationVec(1).multiply(3, 0, 3))); close(); });
    }

    private void protect() {
        toggle("Drop Protection", c().dropProtect, () -> c().dropProtect = !c().dropProtect);
        toggle("Hotbar komplett sperren", c().hotbarLock, () -> c().hotbarLock = !c().hotbarLock);
        button("Item schützen", () -> pick(s -> c().protectedItems.add(Zyk.id(s))));
        for (String id : new ArrayList<>(c().protectedItems)) button("✖ " + id.replace("minecraft:", ""), () -> c().protectedItems.remove(id));
    }

    private void inventory() {
        field("inv", "Name", () -> invName, s -> invName = s);
        button("Aktuelles Inventar speichern", () -> {
            if (!invName.isBlank()) c().inventories.put(invName, client.player.getInventory().getMainStacks().stream().map(Zyk::id).toList());
        });
        for (var e : new ArrayList<>(c().inventories.entrySet())) {
            button("✖ " + e.getKey() + " löschen", () -> c().inventories.remove(e.getKey()));
            for (int i = 0; i < e.getValue().size(); i++) {
                int bx = x + 100 + (i % 9) * 18, by = row + (i / 9) * 18;
                if (by >= y + 28 && by + 16 <= y + H - 24)
                    g.drawItem(new ItemStack(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of(e.getValue().get(i)))), bx, by);
            }
            row += 76;
        }
    }

    // ---------- Eingaben ----------
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        double a = sx(click.x()), b = sy(click.y());
        for (Hit h : hits) if (h.in(a, b)) {
            focus = null;
            Ui.sound("click", 0.95f + (float) Math.random() * 0.1f);
            if (h.drag) dragging = h;
            h.click.at(a, b);
            return true;
        }
        focus = null;
        return true;
    }

    @Override public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging != null) dragging.click.at(sx(click.x()), sy(click.y()));
        return true;
    }

    @Override public boolean mouseReleased(Click click) {
        if (dragging != null && page == Page.DESIGN) { // GUI-Größe erst beim Loslassen anwenden
            Hit h = dragging; dragging = null;
            h.click.at(sx(click.x()), sy(click.y()));
        }
        dragging = null;
        return true;
    }

    @Override public boolean mouseScrolled(double a, double b, double h, double v) {
        scroll = Math.max(0, Math.min(scroll - (int) (v * 18), Math.max(0, row + scroll - (y + H - 24))));
        return true;
    }

    @Override public boolean charTyped(CharInput input) {
        if (focus == null) return false;
        String s = focusGet.get();
        if (s.equals("0")) s = "";
        if (s.length() < 24) focusSet.accept(s + input.asString());
        return true;
    }

    @Override public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (focus != null) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                String s = focusGet.get();
                if (!s.isEmpty()) focusSet.accept(s.substring(0, s.length() - 1));
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_ESCAPE) { focus = null; return true; }
            return true;
        }
        return super.keyPressed(input);
    }
}
