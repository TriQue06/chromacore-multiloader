package net.trique.chromacore.client.shimmer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.trique.chromacore.Constants;
import org.joml.Matrix4f;

/**
 * Shared drawing for the flat 2D shimmer sprites. Same technique as the Celestine runes: the "text"
 * render type (no directional shading, full-bright, alpha fade), one quad per side.
 *
 * glyphs.png is a 4x2 atlas of 16x16 cells:
 * 0 eye, 1 spiral, 2 spore, 3 dust star, 4 fang crescent, 5 broken rune, 6 tear, 7 dust cluster.
 */
public final class ShimmerGlyphs {

    public static final Identifier ATLAS = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/shimmer/glyphs.png");
    public static final Identifier SIGIL = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/shimmer/sigil.png");
    public static final RenderType ATLAS_TYPE = RenderTypes.text(ATLAS);
    public static final RenderType SIGIL_TYPE = RenderTypes.text(SIGIL);
    public static final int COUNT = 8;

    private ShimmerGlyphs() {
    }

    public static float u0(int glyph) {
        return (glyph % 4) * 0.25F;
    }

    public static float v0(int glyph) {
        return (glyph / 4) * 0.5F;
    }

    /** A square in the local XZ plane, both windings. */
    public static void quad(Matrix4f pose, VertexConsumer buffer, float h, float u0, float v0, float u1, float v1, int color) {
        int light = LightCoordsUtil.FULL_BRIGHT;
        buffer.addVertex(pose, -h, 0.0F, -h).setColor(color).setUv(u0, v0).setLight(light);
        buffer.addVertex(pose, -h, 0.0F, h).setColor(color).setUv(u0, v1).setLight(light);
        buffer.addVertex(pose, h, 0.0F, h).setColor(color).setUv(u1, v1).setLight(light);
        buffer.addVertex(pose, h, 0.0F, -h).setColor(color).setUv(u1, v0).setLight(light);
        buffer.addVertex(pose, h, 0.0F, -h).setColor(color).setUv(u1, v0).setLight(light);
        buffer.addVertex(pose, h, 0.0F, h).setColor(color).setUv(u1, v1).setLight(light);
        buffer.addVertex(pose, -h, 0.0F, h).setColor(color).setUv(u0, v1).setLight(light);
        buffer.addVertex(pose, -h, 0.0F, -h).setColor(color).setUv(u0, v0).setLight(light);
    }

    public static void glyph(Matrix4f pose, VertexConsumer buffer, int glyph, float size, int color) {
        float u = u0(glyph);
        float v = v0(glyph);
        quad(pose, buffer, size * 0.5F, u, v, u + 0.25F, v + 0.5F, color);
    }

    public static void sigil(Matrix4f pose, VertexConsumer buffer, float size, int color) {
        quad(pose, buffer, size * 0.5F, 0.0F, 0.0F, 1.0F, 1.0F, color);
    }

    // ------------------------------------------------------------------ deterministic noise

    public static int hash(long x) {
        x = (x ^ (x >>> 33)) * 0xff51afd7ed558ccdL;
        x = (x ^ (x >>> 33)) * 0xc4ceb9fe1a85ec53L;
        x ^= x >>> 33;
        return (int) (x & 0x7fffffff);
    }

    public static float unit(long x) {
        return (hash(x) % 10000) / 10000.0F;
    }

    /**
     * Shared "is this entity glitching right now" schedule, so the aura, the body distortion and
     * the HUD agree. Short 2-tick flickers about 7% of the time plus a longer tear every few seconds.
     */
    public static float glitch(float age, int seed) {
        long window = (long) Math.floor(age / 2.0F);
        if (hash(window * 31L + seed) % 100 < 7) {
            return 1.0F;
        }
        long longWindow = (long) Math.floor(age / 50.0F);
        float offset = unit(longWindow * 977L + seed) * 40.0F;
        float local = age - longWindow * 50.0F - offset;
        return local >= 0.0F && local < 6.0F ? 0.7F : 0.0F;
    }
}
