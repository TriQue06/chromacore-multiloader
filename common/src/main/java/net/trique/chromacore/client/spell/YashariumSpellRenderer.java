package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.Constants;
import net.trique.chromacore.client.shimmer.ShimmerGlyphs;
import net.trique.chromacore.entity.YashariumSpellEntity;

/**
 * Yasharium sigils. The wand spell draws three, one in each of the XZ, XY and YZ planes. During
 * the formation they appear one after another, each popping into place and starting to turn
 * slowly about its own axis; then all three speed up together, from a lazy drift to a blur, draw in
 * for a moment and burst: they swell to several times their size and fade, while a faster
 * shockwave copy races ahead and a bright core flares in the middle. The ore spell is a single
 * horizontal sigil that blooms, then bursts the same way.
 */
public class YashariumSpellRenderer extends EntityRenderer<YashariumSpellEntity, YashariumSpellRenderer.State> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/yasharium_spell/circle.png");
    private static final RenderType TYPE = RenderTypes.text(TEXTURE);

    private static final float WAND_SIZE = 10.0F;
    private static final float WAND_BURST_SIZE = 52.0F;
    private static final float ORE_SIZE = 8.0F;
    private static final float ORE_BURST_SIZE = 20.0F;
    /** Shockwave copy reaches this many times the burst size. */
    private static final float WAVE_SCALE = 1.35F;

    /** Ticks a sigil takes to pop into place during the formation. */
    private static final float APPEAR_TICKS = 14.0F;
    /** Ticks of the "drawing in" just before the burst. */
    private static final float SQUEEZE_TICKS = 8.0F;
    private static final float SQUEEZE = 0.15F;
    /** Spin speed in degrees per tick: slow while forming, very fast at the burst. */
    private static final float SPIN_START = 1.2F;
    private static final float SPIN_END = 48.0F;
    private static final float SPIN_CURVE = 2.5F;
    private static final float[] SPIN_DIR = {1.0F, -1.1F, 0.9F};
    private static final float[] SEED_MUL = {1.0F, 0.7F, 1.3F};

    public YashariumSpellRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.kind == YashariumSpellEntity.Kind.WAND) {
            this.submitWand(state, poseStack, collector);
        } else {
            this.submitOre(state, poseStack, collector);
        }
        super.submit(state, poseStack, collector, camera);
    }

    private void submitWand(State state, PoseStack poseStack, SubmitNodeCollector collector) {
        YashariumSpellEntity.Kind kind = state.kind;
        float t = state.age;
        float build = kind.buildTicks;
        float accel = build - kind.formTicks;
        // extra spin shared by all three once they speed up together: the integral of
        // (SPIN_END - SPIN_START) * u^SPIN_CURVE over the acceleration, then full speed through the burst
        float u = Mth.clamp((t - kind.formTicks) / accel, 0.0F, 1.0F);
        float extra = (SPIN_END - SPIN_START) * (accel * (float) Math.pow(u, SPIN_CURVE + 1.0F) / (SPIN_CURVE + 1.0F)
                + Math.max(0.0F, t - build));

        if (t < build) {
            float squeeze = Mth.clamp((t - (build - SQUEEZE_TICKS)) / SQUEEZE_TICKS, 0.0F, 1.0F);
            float squeezeScale = 1.0F - SQUEEZE * squeeze * squeeze;
            for (int i = 0; i < 3; i++) {
                float local = t - i * YashariumSpellEntity.FORM_STAGGER;
                if (local <= 0.0F) {
                    continue;
                }
                float appear = Mth.clamp(local / APPEAR_TICKS, 0.0F, 1.0F);
                float size = WAND_SIZE * easeOutBack(appear) * squeezeScale;
                float alpha = Mth.clamp(local / 6.0F, 0.0F, 1.0F);
                float spin = state.seed * SEED_MUL[i] + SPIN_DIR[i] * (SPIN_START * local + extra);
                this.sigil(poseStack, collector, size, spin, alpha, i);
            }
            return;
        }

        float b = Mth.clamp((t - build) / kind.burstTicks, 0.0F, 1.0F);
        float from = WAND_SIZE * (1.0F - SQUEEZE);
        // main sigils swell and fade
        float size = from + (WAND_BURST_SIZE - from) * easeOutQuart(b);
        float alpha = (float) Math.pow(1.0F - b, 1.4F);
        // the shockwave copy runs ahead and is gone by 60%
        float wb = Math.min(1.0F, b * 1.6F);
        float waveSize = from + (WAND_BURST_SIZE * WAVE_SCALE - from) * easeOutQuart(wb);
        float waveAlpha = 0.6F * (float) Math.pow(1.0F - wb, 1.5F);
        // a bright core flares in the first 40%
        float cb = Math.min(1.0F, b * 2.5F);
        float coreSize = WAND_SIZE * (0.3F + 1.4F * easeOutCubic(cb));
        float coreAlpha = 0.9F * (1.0F - cb);
        for (int i = 0; i < 3; i++) {
            float spin = state.seed * SEED_MUL[i] + SPIN_DIR[i] * (SPIN_START * (t - i * YashariumSpellEntity.FORM_STAGGER) + extra);
            this.sigil(poseStack, collector, waveSize, -spin * 0.5F + 45.0F, waveAlpha, i);
            this.sigil(poseStack, collector, size, spin, alpha, i);
            this.sigil(poseStack, collector, coreSize, -spin, coreAlpha, i);
        }
    }

    private void submitOre(State state, PoseStack poseStack, SubmitNodeCollector collector) {
        YashariumSpellEntity.Kind kind = state.kind;
        float t = state.age;
        float build = kind.buildTicks;
        float spin = state.seed + t * 18.0F;
        if (t < build) {
            this.sigil(poseStack, collector, ORE_SIZE * easeOutCubic(Mth.clamp(t / build, 0.0F, 1.0F)), spin, 1.0F, 0);
            return;
        }
        float b = Mth.clamp((t - build) / kind.burstTicks, 0.0F, 1.0F);
        float wb = Math.min(1.0F, b * 1.6F);
        this.sigil(poseStack, collector, ORE_SIZE + (ORE_BURST_SIZE * WAVE_SCALE - ORE_SIZE) * easeOutQuart(wb),
                -spin * 0.5F + 45.0F, 0.6F * (float) Math.pow(1.0F - wb, 1.5F), 0);
        this.sigil(poseStack, collector, ORE_SIZE + (ORE_BURST_SIZE - ORE_SIZE) * easeOutQuart(b),
                spin, (float) Math.pow(1.0F - b, 1.4F), 0);
    }

    /** plane 0 = horizontal (XZ), 1 = XY, 2 = YZ; {@code spin} turns it about its own normal. */
    private void sigil(PoseStack poseStack, SubmitNodeCollector collector, float size, float spin, float alpha, int plane) {
        if (size <= 0.01F || alpha <= 0.02F) {
            return;
        }
        poseStack.pushPose();
        if (plane == 1) {
            poseStack.rotateDegrees(Axis.XP, 90.0F);
        } else if (plane == 2) {
            poseStack.rotateDegrees(Axis.ZP, 90.0F);
        }
        poseStack.rotateDegrees(Axis.YP, spin);
        int color = ARGB.white(alpha);
        collector.submitCustomGeometry(poseStack, TYPE, (pose, buffer) -> ShimmerGlyphs.sigil(pose.pose(), buffer, size, color));
        poseStack.popPose();
    }

    private static float easeOutCubic(float x) {
        float u = 1.0F - x;
        return 1.0F - u * u * u;
    }

    private static float easeOutQuart(float x) {
        float u = 1.0F - x;
        return 1.0F - u * u * u * u;
    }

    private static float easeOutBack(float x) {
        float c1 = 1.7F;
        float c3 = c1 + 1.0F;
        float u = x - 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }

    @Override
    protected AABB getBoundingBoxForCulling(YashariumSpellEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(WAND_BURST_SIZE * WAVE_SCALE * 0.5);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(YashariumSpellEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.kind = entity.getKind();
        state.age = entity.getSpellAge(partialTicks);
        state.seed = entity.getYRot();
    }

    public static class State extends EntityRenderState {
        public YashariumSpellEntity.Kind kind = YashariumSpellEntity.Kind.WAND;
        public float age;
        public float seed;
    }
}
