package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.entity.PhoenixOreBurstEntity;

/**
 * The phoenixtone ore's phoenix circle, animated exactly like the yasharium ore sigil: it grows in,
 * spinning, then swells far bigger with a fainter shockwave copy and fades.
 */
public class PhoenixOreBurstRenderer extends EntityRenderer<PhoenixOreBurstEntity, PhoenixOreBurstRenderer.State> {

    private static final float SIZE = 8.0F;
    private static final float BURST_SIZE = 20.0F;
    private static final float WAVE_SCALE = 1.35F;
    /** Just above the ore's centre so the circle is not hidden inside the floor of the hole. */
    private static final float LIFT = 0.02F;

    public PhoenixOreBurstRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.age;
        float build = PhoenixOreBurstEntity.BUILD_TICKS;
        float spin = state.seed + t * 18.0F;
        if (t < build) {
            PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CIRCLE, LIFT,
                    SIZE * easeOutCubic(Mth.clamp(t / build, 0.0F, 1.0F)), spin, 1.0F);
        } else {
            float b = Mth.clamp((t - build) / PhoenixOreBurstEntity.BURST_TICKS, 0.0F, 1.0F);
            float wb = Math.min(1.0F, b * 1.6F);
            PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CIRCLE, LIFT,
                    SIZE + (BURST_SIZE * WAVE_SCALE - SIZE) * easeOutQuart(wb), -spin * 0.5F + 45.0F,
                    0.6F * (float) Math.pow(1.0F - wb, 1.5F));
            PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CIRCLE, LIFT,
                    SIZE + (BURST_SIZE - SIZE) * easeOutQuart(b), spin, (float) Math.pow(1.0F - b, 1.4F));
        }
        super.submit(state, poseStack, collector, camera);
    }

    private static float easeOutCubic(float x) {
        float k = 1.0F - x;
        return 1.0F - k * k * k;
    }

    private static float easeOutQuart(float x) {
        float k = 1.0F - x;
        return 1.0F - k * k * k * k;
    }

    @Override
    protected AABB getBoundingBoxForCulling(PhoenixOreBurstEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(BURST_SIZE * WAVE_SCALE * 0.5F, 1.0, BURST_SIZE * WAVE_SCALE * 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PhoenixOreBurstEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getBurstAge(partialTicks);
        state.seed = entity.getYRot();
    }

    public static class State extends EntityRenderState {
        public float age;
        public float seed;
    }
}
