package net.trique.strangerdepths.client.shimmer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.trique.strangerdepths.client.spell.SpellPlanes;
import org.joml.Quaternionf;

/** Calm shimmer: pale blue glyphs drifting slowly and evenly around the body. */
public final class ShimmerAura {

    /** A sheet of 4x2 glyphs. */
    private static final RenderType GLYPHS = SpellPlanes.type("shimmer/glyphs");
    /** The glyphs used here, by their place on the sheet: dust star, spore, dust cluster and fang crescent. */
    private static final int[] CALM_GLYPHS = {3, 2, 7, 4};
    private static final int COUNT = 3;

    private ShimmerAura() {
    }

    /** {@code seed} picks the glyphs, so every entity keeps its own. */
    public static void submit(float age, int seed, float width, float height, PoseStack poseStack, SubmitNodeCollector collector) {
        for (int i = 0; i < COUNT; i++) {
            float angle = (age * 1.6F + i * 360.0F / COUNT) * Mth.DEG_TO_RAD;
            float radius = width * 0.5F + 0.4F;
            float x = Mth.cos(angle) * radius;
            float y = height * (0.35F + 0.3F * Mth.sin(age * 0.05F + i * 2.1F));
            float z = Mth.sin(angle) * radius;
            float alpha = 0.45F + 0.25F * Mth.sin(age * 0.12F + i * 2.0F);
            float size = 0.18F + 0.08F * height / 1.8F;
            int color = ARGB.color(Math.round(alpha * 255), 214, 232, 255);

            int glyph = CALM_GLYPHS[(Mth.murmurHash3Mixer(seed * 37 + i * 11) & Integer.MAX_VALUE) % CALM_GLYPHS.length];
            float u = (glyph % 4) * 0.25F;
            float v = (glyph / 4) * 0.5F;

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.rotate(new Quaternionf().rotateY(-angle).rotateZ(Mth.sin(age * 0.08F + i) * 0.4F));
            collector.submitCustomGeometry(poseStack, GLYPHS,
                    (pose, buffer) -> SpellPlanes.quad(pose.pose(), buffer, size * 0.5F, u, v, u + 0.25F, v + 0.5F, color));
            poseStack.popPose();
        }
    }
}
