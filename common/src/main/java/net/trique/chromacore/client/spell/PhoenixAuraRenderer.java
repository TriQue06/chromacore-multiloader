package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.CelestineSpellTimeline;
import net.trique.chromacore.entity.PhoenixAuraEntity;

/**
 * The phoenix spell that keeps turning in the middle of a Phoenix bearer: the circle at the waist,
 * spinning like the big spell, and the flame cross at the feet turning the other way at half speed.
 */
public class PhoenixAuraRenderer extends EntityRenderer<PhoenixAuraEntity, PhoenixRenderState> {

    public PhoenixAuraRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(PhoenixRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.hasHost) {
            return;
        }
        float a = state.age;
        float appear = CelestineSpellTimeline.easeOutBack(CelestineSpellTimeline.progress(a, 0.0F, 10.0F), 2.0F);
        float circle = Mth.clamp(state.hostWidth * 4.4F, 2.4F, 7.0F) * appear * (1.0F + 0.03F * Mth.sin(a * 0.5F));
        float spin = 9.0F * a;

        poseStack.pushPose();
        poseStack.translate(state.hostX, state.hostY, state.hostZ);
        PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CIRCLE, state.hostHeight * 0.5F, circle, -spin, 1.0F);
        PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CROSS, 0.04F, circle * 0.9F, spin * 0.5F, 1.0F);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(PhoenixAuraEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(5.0, 3.0, 5.0);
    }

    @Override
    public PhoenixRenderState createRenderState() {
        return new PhoenixRenderState();
    }

    @Override
    public void extractRenderState(PhoenixAuraEntity entity, PhoenixRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getAuraAge(partialTicks);
        LivingEntity host = entity.getHost();
        state.hasHost = host != null;
        if (host != null) {
            // draw at the host's own interpolated position: no lag behind a moving player
            Vec3 offset = host.getPosition(partialTicks).subtract(entity.getPosition(partialTicks));
            state.hostX = (float) offset.x;
            state.hostY = (float) offset.y;
            state.hostZ = (float) offset.z;
            state.hostWidth = host.getBbWidth();
            state.hostHeight = host.getBbHeight();
        }
    }
}
