package de.zyk1or.tweaks;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.*;

public class Effects {
    public static final String[] TYPES = {"Shockwave", "Vortex", "Comet Swarm"};
    private record Active(Vec3d pos, int type, int color, float size, float density, long start, float life) { }
    private static final List<Active> ACTIVE = new ArrayList<>();
    private static final Map<Integer, Long> ATTACKED = new HashMap<>();

    public static int color(Config.Effect e) { return 0xFFFFFF & MathHelper.hsvToRgb(e.hue % 0.999f, e.sat, e.bri); }

    public static void spawn(Config.Effect e, Vec3d pos) {
        if (!Zyk.cfg.modEnabled || !e.on || ACTIVE.size() > 20) return;
        ACTIVE.add(new Active(pos, e.type, color(e), e.size, e.density, System.currentTimeMillis(), 900f / e.speed));
    }

    public static void attacked(int id) { ATTACKED.put(id, System.currentTimeMillis()); }
    public static boolean recentlyAttacked(int id) {
        Long t = ATTACKED.remove(id);
        return t != null && System.currentTimeMillis() - t < 5000;
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        ACTIVE.removeIf(a -> now - a.start > a.life);
        ATTACKED.values().removeIf(t -> now - t > 5000);
    }

    public static void render(WorldRenderContext ctx) {
        if (ACTIVE.isEmpty() || ctx.consumers() == null || ctx.matrices() == null) return;
        Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayers.debugQuads());
        long now = System.currentTimeMillis();
        for (Active a : ACTIVE) {
            float t = MathHelper.clamp((now - a.start) / a.life, 0f, 1f);
            ctx.matrices().push();
            ctx.matrices().translate(a.pos.x - cam.x, a.pos.y - cam.y, a.pos.z - cam.z);
            Matrix4f m = ctx.matrices().peek().getPositionMatrix();
            int alpha = (int) (230 * (1 - t));
            int col = (alpha << 24) | a.color;
            if (a.type == 0) { // Shockwave: zwei glühende Ringe
                float r = (0.3f + 2.2f * (1 - (1 - t) * (1 - t))) * a.size;
                ring(vc, m, r, 0.14f * a.density, 0.1f, col);
                ring(vc, m, r * 0.65f, 0.08f * a.density, 0.9f, col);
            } else if (a.type == 1) { // Vortex: drei Spiralen nach oben
                int n = Math.max(6, (int) (18 * a.density));
                for (int s = 0; s < 3; s++) for (int i = 0; i < n; i++) {
                    float f = i / (float) n;
                    float ang = f * 7f + s * 2.094f + t * 9f;
                    float r = (1.2f - f * 0.7f) * a.size;
                    dot(vc, m, MathHelper.cos(ang) * r, f * 2.4f * t + 0.1f, MathHelper.sin(ang) * r, 0.06f, col);
                }
            } else { // Comet Swarm: Kometen mit Schweif
                int n = Math.max(3, (int) (9 * a.density));
                for (int i = 0; i < n; i++) for (int tail = 0; tail < 6; tail++) {
                    float p = Math.max(0, t - tail * 0.035f);
                    float ang = i * 2.399f + p * 2f;
                    float r = p * 2.6f * a.size;
                    float y = 1f + MathHelper.sin(p * 3.14f) * (0.6f + (i % 3) * 0.4f);
                    int c = ((alpha * (6 - tail) / 6) << 24) | a.color;
                    dot(vc, m, MathHelper.cos(ang) * r, y, MathHelper.sin(ang) * r, 0.09f - tail * 0.011f, c);
                }
            }
            ctx.matrices().pop();
        }
    }

    private static void ring(VertexConsumer vc, Matrix4f m, float r, float w, float y, int col) {
        for (int i = 0; i < 48; i++) {
            float a = i * MathHelper.TAU / 48, b = (i + 1) * MathHelper.TAU / 48;
            float ca = MathHelper.cos(a), sa = MathHelper.sin(a), cb = MathHelper.cos(b), sb = MathHelper.sin(b);
            vc.vertex(m, ca * r, y, sa * r).color(col);
            vc.vertex(m, cb * r, y, sb * r).color(col);
            vc.vertex(m, cb * (r + w), y, sb * (r + w)).color(col);
            vc.vertex(m, ca * (r + w), y, sa * (r + w)).color(col);
        }
    }

    private static void dot(VertexConsumer vc, Matrix4f m, float x, float y, float z, float s, int col) {
        // zwei gekreuzte Quadrate, aus jeder Richtung sichtbar
        vc.vertex(m, x - s, y, z).color(col); vc.vertex(m, x, y - s, z).color(col);
        vc.vertex(m, x + s, y, z).color(col); vc.vertex(m, x, y + s, z).color(col);
        vc.vertex(m, x, y, z - s).color(col); vc.vertex(m, x, y - s, z).color(col);
        vc.vertex(m, x, y, z + s).color(col); vc.vertex(m, x, y + s, z).color(col);
    }
}
