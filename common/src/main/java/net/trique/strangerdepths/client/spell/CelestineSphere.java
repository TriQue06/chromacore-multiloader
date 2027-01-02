package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A UV sphere for the Celestine Hammer orb and its blast, written straight into an entity-format
 * buffer. Only the faces turned towards the camera are emitted (the render types used have culling
 * off), and each vertex gets a fresnel term so the rim of the sphere can glow or thicken like glass.
 */
final class CelestineSphere {

    static final int SEGMENTS = 28;
    static final int RINGS = 16;

    /** Unit-sphere grid: [ring][segment] normals, poles included. */
    private static final Vector3f[][] GRID = new Vector3f[RINGS + 1][SEGMENTS + 1];

    static {
        for (int r = 0; r <= RINGS; r++) {
            float lat = Mth.PI * r / RINGS;
            float y = Mth.cos(lat);
            float s = Mth.sin(lat);
            for (int g = 0; g <= SEGMENTS; g++) {
                float lon = Mth.TWO_PI * g / SEGMENTS;
                GRID[r][g] = new Vector3f(Mth.cos(lon) * s, y, Mth.sin(lon) * s);
            }
        }
    }

    /** Colour of one vertex from its fresnel term (0 facing the camera, 1 at the silhouette). */
    @FunctionalInterface
    interface Shade {
        int color(float fresnel);
    }

    private CelestineSphere() {
    }

    /**
     * @param camera camera position relative to the sphere centre
     * @param uRepeat how many times the texture wraps around the equator
     */
    static void draw(PoseStack.Pose pose, VertexConsumer buffer, float radius, Quaternionf rotation, Vector3f camera,
                     float uRepeat, float vRepeat, Shade shade) {
        draw(pose, buffer, radius, rotation, camera, uRepeat, vRepeat, 0.0F, 0.0F, shade);
    }

    /**
     * Same, with the texture scrolled by ({@code uOffset}, {@code vOffset}). When the camera is inside
     * the sphere the inner (far) side is drawn instead, so it is visible from within as well.
     */
    static void draw(PoseStack.Pose pose, VertexConsumer buffer, float radius, Quaternionf rotation, Vector3f camera,
                     float uRepeat, float vRepeat, float uOffset, float vOffset, Shade shade) {
        boolean inside = camera.lengthSquared() < radius * radius;
        int rows = RINGS + 1;
        int cols = SEGMENTS + 1;
        Vector3f[] normals = new Vector3f[rows * cols];
        float[] fresnel = new float[rows * cols];
        Vector3f view = new Vector3f();
        for (int r = 0; r < rows; r++) {
            for (int g = 0; g < cols; g++) {
                Vector3f n = rotation.transform(GRID[r][g], new Vector3f());
                normals[r * cols + g] = n;
                camera.sub(n.x * radius, n.y * radius, n.z * radius, view);
                float d = view.lengthSquared() > 1.0E-6F ? n.dot(view.normalize()) : 1.0F;
                fresnel[r * cols + g] = 1.0F - Math.abs(d);
            }
        }
        int light = LightCoordsUtil.FULL_BRIGHT;
        int[] corners = new int[4];
        for (int r = 0; r < RINGS; r++) {
            for (int g = 0; g < SEGMENTS; g++) {
                corners[0] = r * cols + g;
                corners[1] = (r + 1) * cols + g;
                corners[2] = (r + 1) * cols + g + 1;
                corners[3] = r * cols + g + 1;
                // skip faces turned away from the camera (or, from inside, the near side)
                Vector3f c = new Vector3f();
                for (int k : corners) {
                    c.add(normals[k]);
                }
                c.normalize();
                camera.sub(c.x * radius, c.y * radius, c.z * radius, view);
                if ((c.dot(view) <= 0.0F) != inside) {
                    continue;
                }
                for (int k : corners) {
                    Vector3f n = normals[k];
                    int row = k / cols;
                    int col = k % cols;
                    buffer.addVertex(pose, n.x * radius, n.y * radius, n.z * radius)
                            .setColor(shade.color(fresnel[k]))
                            .setUv((float) col / SEGMENTS * uRepeat + uOffset, (float) row / RINGS * vRepeat + vOffset)
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(light)
                            .setNormal(pose, n.x, n.y, n.z);
                }
            }
        }
    }

    /** Additive layers ignore alpha: brightness is carried in the colour itself. */
    static int additive(int rgb, float brightness) {
        float b = Mth.clamp(brightness, 0.0F, 1.0F);
        return ARGB.color(255, (int) (ARGB.red(rgb) * b), (int) (ARGB.green(rgb) * b), (int) (ARGB.blue(rgb) * b));
    }

    static int translucent(int rgb, float alpha) {
        return ARGB.color((int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F), ARGB.red(rgb), ARGB.green(rgb), ARGB.blue(rgb));
    }
}
