package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.entity.PhoenixRebirthEntity;

import static net.trique.chromacore.entity.CelestineSpellTimeline.easeOutBack;
import static net.trique.chromacore.entity.CelestineSpellTimeline.easeOutCubic;
import static net.trique.chromacore.entity.CelestineSpellTimeline.progress;
import static net.trique.chromacore.entity.PhoenixRebirthEntity.CENTER_Y;
import static net.trique.chromacore.entity.PhoenixRebirthEntity.EXPLODE;
import static net.trique.chromacore.entity.PhoenixRebirthEntity.SPIN;

/**
 * Rebirth: a big flame cross unfolds in the middle of the reborn, spins up ever faster,
 * then explodes outward and burns away in 0.5 s, with a ground circle shockwave under it.
 */
public class PhoenixRebirthRenderer extends EntityRenderer<PhoenixRebirthEntity, PhoenixRenderState> {

    private static final float CROSS_SIZE = 9.0F;

    public PhoenixRebirthRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(PhoenixRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.age;
        float spin = state.yRot + 40.0F * t + 3.0F * t * t;
        if (t < SPIN) {
            float grow = easeOutBack(progress(t, 0.0F, SPIN), 1.8F);
            PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CROSS, CENTER_Y, CROSS_SIZE * grow, spin, 1.0F);
            PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CROSS, CENTER_Y + 0.05F, CROSS_SIZE * 0.6F * grow, -spin * 1.3F, 1.0F);
            PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CIRCLE, 0.05F, 6.0F * grow, -spin * 0.5F, 1.0F);
        } else {
            float e = progress(t, SPIN, SPIN + EXPLODE);
            if (e < 1.0F) {
                float burst = easeOutCubic(e);
                float fade = 1.0F - e * e * e; // stays solid, burns away at the end
                PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CROSS, CENTER_Y, CROSS_SIZE + 22.0F * burst, spin, fade);
                PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CROSS, CENTER_Y + 0.05F, CROSS_SIZE * 0.6F + 34.0F * burst, -spin * 1.3F, fade);
                PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CIRCLE, 0.05F, 6.0F + 30.0F * burst, -spin * 0.5F, fade);
            }
        }
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(PhoenixRebirthEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(22.0, 2.0, 22.0);
    }

    @Override
    public PhoenixRenderState createRenderState() {
        return new PhoenixRenderState();
    }

    @Override
    public void extractRenderState(PhoenixRebirthEntity entity, PhoenixRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getAge(partialTicks);
        state.yRot = entity.getYRot();
    }
}
