package de.zyk1or.tweaks;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Chat {
    public static void handle(String raw) {
        if (!Zyk.cfg.modEnabled || raw.startsWith("[Zyk1or]")) return;
        String line = raw.replaceAll("§.", "").trim();
        if (line.startsWith("[Zyk1or]")) return;
        if (Zyk.cfg.chatDebug) System.out.println("[Zyk1or-Chat] " + line);

        Matcher m = match(Zyk.cfg.paymentPatterns, line);
        if (m != null) {
            long amount = parseMoney(m.group("amount"));
            if (amount > 0) Auction.payment(m.group("name"), amount);
            return;
        }
        m = match(Zyk.cfg.messagePatterns, line);
        if (m != null) Giveaway.message(m.group("name"), m.group("text"));
    }

    private static Matcher match(List<String> patterns, String line) {
        for (String p : patterns) {
            try {
                Matcher m = Pattern.compile(p).matcher(line);
                if (m.find()) return m;
            } catch (Exception ignored) { }
        }
        return null;
    }

    /** "3.000.000" -> 3000000, "1,5M" -> 1500000 */
    public static long parseMoney(String s) {
        s = s.trim().toLowerCase();
        if (s.isEmpty()) return 0;
        long factor = switch (s.charAt(s.length() - 1)) { case 'k' -> 1_000L; case 'm' -> 1_000_000L; case 'b' -> 1_000_000_000L; default -> 1L; };
        try {
            if (factor > 1) return Math.round(Double.parseDouble(s.substring(0, s.length() - 1).replace(',', '.')) * factor);
            return Long.parseLong(s.replaceAll("[.,]\\d{1,2}$", "").replaceAll("[.,]", ""));
        } catch (NumberFormatException e) { return 0; }
    }

    public static String money(long v) { return "$" + String.format(java.util.Locale.GERMANY, "%,d", v); }
}
