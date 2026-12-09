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
 * Yasharium sigils. The wand's reveal draws one on the ground under the caster and a wave running out to the edge
 * of the revealed cube (see {@link #submitWand}). The ore spell is a single horizontal sigil
 * that blooms, then bursts: it swells and fades while a faster shockwave copy races ahead.
 */
public class YashariumSpellRenderer extends EntityRenderer<YashariumSpellEntity, YashariumSpellRenderer.State> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/yasharium_spell/circle.png");
    private static final RenderType TYPE = RenderTypes.text(TEXTURE);

    /** The wand's sigil on the ground. */
    private static final float GROUND_SIZE = 6.0F;
    /** The wand's wave ends this wide: the side of the revealed cube. */
    private static final float WAVE_SIZE = (float) (YashariumSpellEntity.REVEAL_REACH * 2.0);
    private static final float ORE_SIZE = 8.0F;
    private static final float ORE_BURST_SIZE = 20.0F;
    /** Shockwave copy reaches this many times the burst size. */
    private static final float WAVE_SCALE = 1.35F;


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

    /**
     * The wand's reveal, on the ground at the caster's feet: a sigil blooms with a fast spin that slows to a drift,
     * while a faint copy runs out along the ground to the edge of the revealed cube (the outlines light up as it
     * passes them). The sigil then lingers, turning slowly, and fades out after a couple of seconds.
     */
    private void submitWand(State state, PoseStack poseStack, SubmitNodeCollector collector) {
        float t = state.age;
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.06F, 0.0F);
        // the sigil: pops in, spins down from a whirl to a drift, fades out after 2 s
        float bloom = easeOutBack(Mth.clamp(t / 8.0F, 0.0F, 1.0F));
        float spin = state.seed + 30.0F * 10.0F * (1.0F - (float) Math.exp(-t / 10.0F)) + 1.5F * t;
        float out = Mth.clamp((t - 34.0F) / 10.0F, 0.0F, 1.0F);
        this.sigil(poseStack, collector, GROUND_SIZE * bloom * (1.0F + 0.15F * out), spin, 1.0F - out * out, 0);
        // the wave: runs to the edge of the cube with the outlines, fading as it goes
        float w = Mth.clamp(t / YashariumSpellEntity.WAVE_TICKS, 0.0F, 1.0F);
        if (w < 1.0F) {
            float size = GROUND_SIZE + (WAVE_SIZE - GROUND_SIZE) * w;
            this.sigil(poseStack, collector, size, -spin * 0.4F, 0.55F * (1.0F - w) * Mth.clamp(t / 2.0F, 0.0F, 1.0F), 0);
        }
        poseStack.popPose();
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
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(WAVE_SIZE * 0.5 + 1.0);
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
