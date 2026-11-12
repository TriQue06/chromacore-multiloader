package net.trique.chromacore.client.shimmer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/** Glyphs orbiting a shimmering entity; more of them, and they jump around, while it glitches. */
public final class ShimmerAura {

    private ShimmerAura() {
    }

    public static void submit(float age, int seed, float width, float height, PoseStack poseStack, SubmitNodeCollector collector) {
        float glitch = ShimmerGlyphs.glitch(age, seed);
        int count = glitch > 0.0F ? 8 : 5;
        for (int i = 0; i < count; i++) {
            long base = seed * 31L + i * 7L;
            float direction = i % 2 == 0 ? 1.0F : -1.3F;
            float angle = (age * 3.5F * direction + i * 360.0F / count) * Mth.DEG_TO_RAD;
            float radius = width * 0.5F + 0.45F + 0.15F * Mth.sin(age * 0.07F + i);
            float climb = (i * 0.37F + age * 0.006F * (1 + i % 3)) % 1.0F;
            float x = Mth.cos(angle) * radius;
            float y = height * (0.12F + 0.78F * climb);
            float z = Mth.sin(angle) * radius;
            if (glitch > 0.0F) {
                long frame = (long) (age / 2.0F);
                x += (ShimmerGlyphs.unit(base + frame) - 0.5F) * 0.5F * glitch;
                y += (ShimmerGlyphs.unit(base + frame + 3) - 0.5F) * 0.4F * glitch;
                z += (ShimmerGlyphs.unit(base + frame + 7) - 0.5F) * 0.5F * glitch;
            }
            float size = 0.22F + 0.12F * height / 1.8F;
            float alpha = glitch > 0.0F ? 1.0F : Mth.clamp(0.55F + 0.45F * Mth.sin(age * 0.9F + i * 2.0F), 0.0F, 1.0F);
            if (alpha < 0.12F) {
                continue;
            }
            int glyph = ShimmerGlyphs.hash(base) % ShimmerGlyphs.COUNT;
            float ax = ShimmerGlyphs.unit(base + 1) - 0.5F;
            float ay = ShimmerGlyphs.unit(base + 2) - 0.5F;
            float az = ShimmerGlyphs.unit(base + 3) - 0.5F;
            float len = Mth.sqrt(ax * ax + ay * ay + az * az) + 1.0E-4F;

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.rotate(new Quaternionf().rotateAxis(age * (5.0F + i) * Mth.DEG_TO_RAD, ax / len, ay / len, az / len));
            int color = ARGB.white(alpha);
            collector.submitCustomGeometry(poseStack, ShimmerGlyphs.ATLAS_TYPE,
                    (pose, buffer) -> ShimmerGlyphs.glyph(pose.pose(), buffer, glyph, size, color));
            poseStack.popPose();
        }
    }

    /** Calm shimmer: glyphs drifting slowly and evenly around the body, tinted pale blue, never glitching. */
    private static final int[] CALM_GLYPHS = {3, 2, 7, 4};

    public static void submitCalm(float age, int seed, float width, float height, PoseStack poseStack, SubmitNodeCollector collector) {
        int count = 3;
        for (int i = 0; i < count; i++) {
            long base = seed * 37L + i * 11L;
            float angle = (age * 1.6F + i * 360.0F / count) * Mth.DEG_TO_RAD;
            float radius = width * 0.5F + 0.4F;
            float y = height * (0.35F + 0.3F * Mth.sin(age * 0.05F + i * 2.1F));
            float x = Mth.cos(angle) * radius;
            float z = Mth.sin(angle) * radius;
            float alpha = 0.45F + 0.25F * Mth.sin(age * 0.12F + i * 2.0F);
            float size = 0.18F + 0.08F * height / 1.8F;
            int glyph = CALM_GLYPHS[ShimmerGlyphs.hash(base) % CALM_GLYPHS.length];

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.rotate(new Quaternionf().rotateY(-angle).rotateZ(Mth.sin(age * 0.08F + i) * 0.4F));
            int color = ARGB.color(Math.round(alpha * 255), 214, 232, 255);
            collector.submitCustomGeometry(poseStack, ShimmerGlyphs.ATLAS_TYPE,
                    (pose, buffer) -> ShimmerGlyphs.glyph(pose.pose(), buffer, glyph, size, color));
            poseStack.popPose();
        }
    }
}
