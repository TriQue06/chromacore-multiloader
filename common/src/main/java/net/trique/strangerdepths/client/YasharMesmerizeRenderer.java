package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.YasharMesmerizeEntity;
import net.trique.strangerdepths.util.Easing;

/** Draws the eye above whoever used a Yashar Eye: rising, spinning and trembling until it bursts. */
public class YasharMesmerizeRenderer extends EntityRenderer<YasharMesmerizeEntity, YasharMesmerizeRenderer.State> {

    private static final float CAST_SIZE = 1.3F;
    /** The eye spins this many degrees until it bursts, faster and faster. */
    private static final float SPIN = 900.0F;

    public YasharMesmerizeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(YasharMesmerizeEntity eye, float partial) {
        return eye.getInterpolatedBoundingBox(partial).inflate(2.0, 5.0, 2.0);
    }

    @Override
    public void extractRenderState(YasharMesmerizeEntity eye, State state, float partial) {
        super.extractRenderState(eye, state, partial);
        state.id = eye.getId();
        state.age = eye.getSpellAge(partial);
        LivingEntity host = eye.getHost();
        // drawn at the host's own interpolated position, so that it never lags behind
        state.offset = host == null ? null : host.getPosition(partial).subtract(eye.getPosition(partial))
                .add(0.0, YasharMesmerizeEntity.heightAbove(host, state.age), 0.0);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.offset == null || state.age >= YasharMesmerizeEntity.BURST_TICK) {
            return;
        }
        float age = state.age;
        float progress = Easing.progress(age, 0.0F, YasharMesmerizeEntity.BURST_TICK);
        // swells up right before it bursts
        float size = CAST_SIZE * (0.4F + 0.6F * progress) * (1.0F + 0.4F * Mth.clamp((progress - 0.8F) / 0.2F, 0.0F, 1.0F));
        float tremble = 0.09F * progress;
        poseStack.pushPose();
        poseStack.translate(state.offset.x + tremble * Mth.sin(age * 5.1F),
                state.offset.y + tremble * Mth.sin(age * 6.3F),
                state.offset.z + tremble * Mth.cos(age * 5.7F));
        YasharEyePicture.submit(poseStack, collector, camera, size, SPIN * progress * progress, age, state.id, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    public static class State extends EntityRenderState {
        public int id;
        public float age;
        /** From the entity to the middle of the eye; null while the host is unknown. */
        public Vec3 offset;
    }
}
