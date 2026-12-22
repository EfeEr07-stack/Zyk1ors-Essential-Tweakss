package de.zyk1or.tweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Config {
    public boolean modEnabled = true;
    public int theme = 0, font = 0;
    public float uiScale = 1f, volume = 0.7f;
    public boolean particles = true;

    public static class Effect {
        public boolean on = true;
        public int type = 0;
        public float size = 1f, density = 1f, speed = 1f, hue = 0.72f, sat = 0.45f, bri = 1f;
    }
    public Effect totem = new Effect(), kill = new Effect(), mace = new Effect();

    public float totemPopScale = 1f;
    public boolean totemPopShown = true;
    public float[] hand = {1f, 0f, 0f, 0f}, offhand = {1f, 0f, 0f, 0f}; // Größe, X, Y, Z
    public float droppedScale = 1f;

    public boolean dropProtect = true, hotbarLock = false;
    public Set<String> protectedItems = new LinkedHashSet<>();

    public boolean counter = true;
    public Set<String> counted = new LinkedHashSet<>(List.of("minecraft:totem_of_undying", "minecraft:end_crystal", "minecraft:golden_apple"));
    public Map<String, List<String>> inventories = new LinkedHashMap<>();

    public int auctionSeconds = 40, extendSeconds = 16;
    public long startBid = 2;
    public boolean stacking = true, antiSnipe = true, auctionCard = true;
    public int giveawaySeconds = 60;
    public String codeword = "zyk", moneyPrize = "1000";
    public long earnings = 0;
    public int auctionsDone = 0, giveawaysDone = 0;
    public boolean hideEarnings = true, chatDebug = false;

    // Regex mit den Gruppen (?<name>) und (?<amount>) bzw. (?<text>). Mit ^ verankert = fälschungssicher.
    public List<String> paymentPatterns = new ArrayList<>(List.of(
        "^\\[HugoSMP\\]\\s*(?<name>\\.?\\w{2,16}) hat dir \\$\\s?(?<amount>[\\d.,]+[kKmMbB]?) (?:gezahlt|überwiesen|gesendet|gegeben)",
        "^\\[HugoSMP\\]\\s*Du hast \\$\\s?(?<amount>[\\d.,]+[kKmMbB]?) von (?<name>\\.?\\w{2,16}) (?:erhalten|bekommen)",
        "^\\[HugoSMP\\]\\s*You (?:have )?received \\$\\s?(?<amount>[\\d.,]+[kKmMbB]?) from (?<name>\\.?\\w{2,16})"));
    public List<String> messagePatterns = new ArrayList<>(List.of(
        "^\\[?(?:MSG|PM)\\]?\\s*\\[?(?<name>\\.?\\w{2,16})\\s*(?:->|→|»|➜)\\s*(?:[Dd]ir|[Mm]ir|[Dd]u|me)\\]?\\s*[:»]?\\s*(?<text>.+)$",
        "^\\[?(?<name>\\.?\\w{2,16})\\s*(?:->|→|➜)\\s*(?:[Dd]ir|[Mm]ir|[Dd]u|me)\\]?\\s*[:»]?\\s*(?<text>.+)$",
        "^(?<name>\\.?\\w{2,16}) (?:whispers to you|flüstert dir(?: zu)?): (?<text>.+)$"));

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("zyk1or.json"); }

    public static Config load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) { System.err.println("[Zyk1or] Config kaputt: " + e); }
        return new Config();
    }

    public void save() {
        try { Files.writeString(file(), GSON.toJson(this)); }
        catch (IOException e) { System.err.println("[Zyk1or] Speichern fehlgeschlagen: " + e); }
    }
}
