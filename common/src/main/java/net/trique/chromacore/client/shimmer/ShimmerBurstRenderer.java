package net.trique.chromacore.client.shimmer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.entity.ShimmerBurstEntity;
import org.joml.Quaternionf;

/**
 * Tumbling 2D shimmer glyphs flung out of a burst, plus the sigil for onset/blast/end.
 * Every glyph's path is a pure function of (entity id, glyph index, age): identical on every client.
 */
public class ShimmerBurstRenderer extends EntityRenderer<ShimmerBurstEntity, ShimmerBurstRenderState> {

    private static final int[] ONSET_GLYPHS = {0, 1, 2, 3, 4, 5, 6, 7};
    private static final int[] BLAST_GLYPHS = {0, 4, 6, 5, 1, 3};
    private static final int[] GLITCH_GLYPHS = {5, 7, 3, 1};
    private static final int[] END_GLYPHS = {3, 7, 1, 3};

    public ShimmerBurstRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(ShimmerBurstRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        ShimmerBurstEntity.Kind kind = state.kind;
        float age = state.burstAge;
        this.sigils(state, kind, age, poseStack, collector);

        int[] pool = switch (kind) {
            case ONSET -> ONSET_GLYPHS;
            case BLAST -> BLAST_GLYPHS;
            case GLITCH -> GLITCH_GLYPHS;
            case END -> END_GLYPHS;
        };
        for (int i = 0; i < kind.glyphs; i++) {
            long base = state.seed * 7919L + i * 104729L + kind.ordinal() * 31L;
            float delay = kind == ShimmerBurstEntity.Kind.ONSET ? ShimmerGlyphs.unit(base + 1) * 8.0F : ShimmerGlyphs.unit(base + 1) * 3.0F;
            float t = age - delay;
            float life = kind.lifetime - delay - ShimmerGlyphs.unit(base + 2) * 15.0F;
            if (t <= 0.0F || t >= life) {
                continue;
            }
            int glyph = pool[ShimmerGlyphs.hash(base + 3) % pool.length];

            // direction and speed
            float theta = ShimmerGlyphs.unit(base + 4) * Mth.TWO_PI;
            float dy;
            float v0;
            float drag;
            float rise;
            float size;
            switch (kind) {
                case ONSET -> { dy = 0.15F + 0.8F * ShimmerGlyphs.unit(base + 5); v0 = 0.25F + 0.3F * ShimmerGlyphs.unit(base + 6); drag = 0.09F; rise = 0.012F; size = 0.5F + 0.7F * ShimmerGlyphs.unit(base + 7); }
                case BLAST -> { dy = -0.3F + 1.2F * ShimmerGlyphs.unit(base + 5); v0 = 0.35F + 0.4F * ShimmerGlyphs.unit(base + 6); drag = 0.12F; rise = 0.0F; size = 0.45F + 0.45F * ShimmerGlyphs.unit(base + 7); }
                case GLITCH -> { dy = -0.5F + ShimmerGlyphs.unit(base + 5); v0 = 0.15F + 0.15F * ShimmerGlyphs.unit(base + 6); drag = 0.15F; rise = 0.0F; size = 0.35F + 0.25F * ShimmerGlyphs.unit(base + 7); }
                default -> { dy = 0.6F + 0.4F * ShimmerGlyphs.unit(base + 5); v0 = 0.03F + 0.05F * ShimmerGlyphs.unit(base + 6); drag = 0.02F; rise = 0.025F; size = 0.3F + 0.25F * ShimmerGlyphs.unit(base + 7); }
            }
            float horiz = Mth.sqrt(Math.max(0.0F, 1.0F - dy * dy));
            float travel = v0 * (1.0F - (float) Math.exp(-drag * t)) / drag;
            float wobble = 0.15F * Mth.sin(t * 0.3F + i);
            float x = Mth.cos(theta) * horiz * travel + wobble * Mth.sin(theta);
            float y = dy * travel + rise * t + (kind == ShimmerBurstEntity.Kind.ONSET ? 1.0F : 0.0F);
            float z = Mth.sin(theta) * horiz * travel - wobble * Mth.cos(theta);

            // glitch jumps: now and then a glyph snaps sideways for a frame
            if (ShimmerGlyphs.hash((long) (t / 2.0F) * 131L + base) % 13 == 0) {
                x += (ShimmerGlyphs.unit(base + (long) t) - 0.5F) * 0.6F;
                y += (ShimmerGlyphs.unit(base + (long) t + 9) - 0.5F) * 0.4F;
            }

            float pop = easeOutBack(Mth.clamp(t / 6.0F, 0.0F, 1.0F));
            float fade = 1.0F - Mth.clamp((t - life * 0.65F) / (life * 0.35F), 0.0F, 1.0F);
            float flicker = 0.7F + 0.3F * Mth.sin(t * 1.9F + i * 1.3F);
            float alpha = Mth.clamp(fade * flicker, 0.0F, 1.0F);
            if (alpha < 0.1F) {
                continue;
            }

            // tumble around a random axis
            float ax = ShimmerGlyphs.unit(base + 8) - 0.5F;
            float ay = ShimmerGlyphs.unit(base + 9) - 0.5F;
            float az = ShimmerGlyphs.unit(base + 10) - 0.5F;
            float len = Mth.sqrt(ax * ax + ay * ay + az * az) + 1.0E-4F;
            float spinSpeed = kind == ShimmerBurstEntity.Kind.END ? 1.0F + 2.0F * ShimmerGlyphs.unit(base + 11) : 4.0F + 12.0F * ShimmerGlyphs.unit(base + 11);
            float start = ShimmerGlyphs.unit(base + 12) * 360.0F;

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.rotate(new Quaternionf().rotateAxis((start + spinSpeed * t) * Mth.DEG_TO_RAD, ax / len, ay / len, az / len));
            float s = size * pop;
            int color = ARGB.white(alpha);
            collector.submitCustomGeometry(poseStack, ShimmerGlyphs.ATLAS_TYPE,
                    (pose, buffer) -> ShimmerGlyphs.glyph(pose.pose(), buffer, glyph, s, color));
            poseStack.popPose();
        }
        super.submit(state, poseStack, collector, camera);
    }

    private void sigils(ShimmerBurstRenderState state, ShimmerBurstEntity.Kind kind, float age, PoseStack poseStack, SubmitNodeCollector collector) {
        switch (kind) {
            case ONSET -> {
                // ground sigil: bursts open, spins hard and decelerates, then fades
                float size = 10.0F * easeOutBack(Mth.clamp(age / 10.0F, 0.0F, 1.0F));
                float spin = 30.0F * age - 0.15F * age * age;
                float alpha = 1.0F - Mth.clamp((age - 55.0F) / 35.0F, 0.0F, 1.0F);
                this.sigil(poseStack, collector, 0.06F, size, state.yRot + spin, 0.0F, alpha);
                // a smaller one above the head, tilted, counter-spinning
                float size2 = 5.0F * easeOutBack(Mth.clamp((age - 4.0F) / 10.0F, 0.0F, 1.0F));
                float alpha2 = 1.0F - Mth.clamp((age - 40.0F) / 40.0F, 0.0F, 1.0F);
                if (age > 4.0F) {
                    this.sigil(poseStack, collector, 2.6F, size2, -state.yRot - 22.0F * age, 25.0F, alpha2);
                }
            }
            case BLAST -> {
                float size = 4.5F * easeOutBack(Mth.clamp(age / 5.0F, 0.0F, 1.0F));
                float alpha = 1.0F - Mth.clamp(age / 16.0F, 0.0F, 1.0F);
                float tilt = (ShimmerGlyphs.unit(state.seed * 13L) - 0.5F) * 120.0F;
                this.sigil(poseStack, collector, 0.0F, size, state.yRot + 40.0F * age, tilt, alpha);
            }
            case END -> {
                float alpha = 0.45F * Mth.clamp(age / 10.0F, 0.0F, 1.0F) * (1.0F - Mth.clamp((age - 40.0F) / 40.0F, 0.0F, 1.0F));
                this.sigil(poseStack, collector, 0.05F, 6.0F + age * 0.03F, state.yRot + age * 0.8F, 0.0F, alpha);
            }
            default -> {
            }
        }
    }

    private void sigil(PoseStack poseStack, SubmitNodeCollector collector, float y, float size, float spin, float tilt, float alpha) {
        if (size <= 0.01F || alpha < 0.1F) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, y, 0.0F);
        poseStack.rotateDegrees(Axis.YP, -spin);
        if (tilt != 0.0F) {
            poseStack.rotateDegrees(Axis.XP, tilt);
        }
        int color = ARGB.white(Math.min(1.0F, alpha));
        collector.submitCustomGeometry(poseStack, ShimmerGlyphs.SIGIL_TYPE, (pose, buffer) -> ShimmerGlyphs.sigil(pose.pose(), buffer, size, color));
        poseStack.popPose();
    }

    private static float easeOutBack(float x) {
        float c1 = 1.9F;
        float c3 = c1 + 1.0F;
        float t = x - 1.0F;
        return 1.0F + c3 * t * t * t + c1 * t * t;
    }

    @Override
    protected AABB getBoundingBoxForCulling(ShimmerBurstEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(7.0, 5.0, 7.0);
    }

    @Override
    public ShimmerBurstRenderState createRenderState() {
        return new ShimmerBurstRenderState();
    }

    @Override
    public void extractRenderState(ShimmerBurstEntity entity, ShimmerBurstRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.kind = entity.getKind();
        state.burstAge = entity.getBurstAge(partialTicks);
        state.seed = entity.getId();
        state.yRot = entity.getYRot();
    }
}
