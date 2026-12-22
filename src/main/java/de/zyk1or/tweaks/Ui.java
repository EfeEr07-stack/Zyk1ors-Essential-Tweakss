package de.zyk1or.tweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Ui {
    public record Theme(String name, int bgTop, int bgBottom, int accent, int button) { }
    public static final Theme[] THEMES = {
        new Theme("Gletscher", 0xE0101C3A, 0xE0182A50, 0xFF8FE3FF, 0x80305A80),
        new Theme("Kirschblüte", 0xE02A1030, 0xE0401848, 0xFFFF9ECF, 0x80704070),
        new Theme("Glühwürmchen", 0xE00A1A12, 0xE0122A1C, 0xFFD8FF6A, 0x80305030),
        new Theme("Polarnacht", 0xE0081226, 0xE0103038, 0xFF5CFFC0, 0x80205060),
        new Theme("Abendglut", 0xE0240A0E, 0xE0481C10, 0xFFFFA040, 0x80703020)
    };
    public static final String[] FONTS = {"Minecraft", "Poppins", "Lora", "Mono"};
    private static final String[] FONT_IDS = {null, "poppins", "lora", "mono"};

    public static Theme theme() { return THEMES[Math.floorMod(Zyk.cfg.theme, THEMES.length)]; }

    public static MutableText text(String s) {
        MutableText t = Text.literal(s);
        String f = FONT_IDS[Math.floorMod(Zyk.cfg.font, FONT_IDS.length)];
        return f == null ? t : t.setStyle(Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("zyk1or", f))));
    }

    public static void draw(DrawContext c, String s, int x, int y, int color) {
        c.drawText(MinecraftClient.getInstance().textRenderer, text(s), x, y, color, true);
    }

    public static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(text(s)); }

    public static void center(DrawContext c, String s, int cx, int y, int color) { draw(c, s, cx - width(s) / 2, y, color); }

    public static void sound(String name, float pitch) {
        if (Zyk.cfg.volume <= 0) return;
        MinecraftClient.getInstance().getSoundManager().play(
                PositionedSoundInstance.ui(SoundEvent.of(Identifier.of("zyk1or", name)), pitch, Zyk.cfg.volume));
    }

    public static void rounded(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 2, y + h - 2, color);
        c.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    public static void border(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y + 1, x + 1, y + h - 1, color);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        Theme t = theme();
        c.fillGradient(x, y, x + w, y + h, t.bgTop, t.bgBottom);
        border(c, x - 1, y - 1, w + 2, h + 2, t.accent);
        decorate(c, x, y, w, h);
    }

    /** Günstige Deko: max. ~40 kleine Rechtecke pro Frame. */
    private static void decorate(DrawContext c, int x, int y, int w, int h) {
        double time = Zyk.cfg.particles ? System.currentTimeMillis() / 1000.0 : 0;
        int idx = Math.floorMod(Zyk.cfg.theme, THEMES.length);
        if (idx == 0) { // Eiszapfen oben + Schnee
            for (int i = 0; i < w; i += 7) {
                int len = 3 + (i * 37 % 11);
                c.fill(x + i, y - 2, x + i + 5, y + 2, 0xFFE8F8FF);
                c.fill(x + i + 2, y + 2, x + i + 3, y + len, 0xC0BEE8FF);
            }
        }
        if (idx == 3) { // Nordlicht-Bänder
            for (int i = 0; i < w; i += 6) {
                int o = (int) (Math.sin(i / 30.0 + time) * 5);
                c.fillGradient(x + i, y + 8 + o, x + i + 6, y + 30 + o, 0x405CFFC0, 0x00804CFF);
            }
            return;
        }
        for (int i = 0; i < 28; i++) {
            double speed = idx == 4 ? -14 - i % 7 : idx == 2 ? Math.sin(i) * 4 : 8 + i % 9;
            int px = x + 3 + (int) Math.floorMod((long) (i * 97 + Math.sin(time + i) * 8), (long) (w - 6));
            int py = y + 3 + (int) Math.floorMod((long) (i * 53 + time * speed), (long) (h - 6));
            int col = switch (idx) { case 0 -> 0x90FFFFFF; case 1 -> 0xB0FFB7DA; case 2 -> (Math.sin(time * 2 + i) > 0 ? 0xD0E8FF70 : 0x40E8FF70); default -> 0xB0FF9030; };
            c.fill(px, py, px + 2, py + (idx == 1 ? 3 : 2), col);
            if (idx == 1) c.fill(px + 2, py + 1, px + 3, py + 2, col);
        }
    }
}
