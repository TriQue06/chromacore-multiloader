package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.PhoenixBoltEntity;
import org.joml.Quaternionf;

/**
 * A phoenix sigil in flight: a small phoenix circle with a flame cross behind it, face forward along its path,
 * spinning fast about it. It blooms at the wand's tip, then flies.
 */
public class PhoenixBoltRenderer extends EntityRenderer<PhoenixBoltEntity, PhoenixRenderState> {

    private static final float CIRCLE_SIZE = 1.3F;
    private static final float CROSS_SIZE = 2.1F;

    public PhoenixBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(PhoenixRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float a = state.age;
        // blooms at the wand's tip before it flies
        float pop = easeOutBack(Mth.clamp(a / PhoenixBoltEntity.HOLD_TICKS, 0.0F, 1.0F));
        poseStack.pushPose();
        // the planes are drawn flat (normal +Y): turn that normal onto the flight direction
        poseStack.rotate(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, state.dirX, state.dirY, state.dirZ));
        float spin = 40.0F * a;
        PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CROSS, -0.08F, CROSS_SIZE * pop, state.yRot - spin * 0.6F, 0.85F);
        PhoenixPlanes.submit(poseStack, collector, PhoenixPlanes.CIRCLE, 0.0F, CIRCLE_SIZE * pop, state.yRot + spin, 1.0F);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static float easeOutBack(float x) {
        float c1 = 2.0F;
        float u = x - 1.0F;
        return 1.0F + (c1 + 1.0F) * u * u * u + c1 * u * u;
    }

    @Override
    protected AABB getBoundingBoxForCulling(PhoenixBoltEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(CROSS_SIZE);
    }

    @Override
    public PhoenixRenderState createRenderState() {
        return new PhoenixRenderState();
    }

    @Override
    public void extractRenderState(PhoenixBoltEntity entity, PhoenixRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getBoltAge(partialTicks);
        state.yRot = entity.getYRot();
        Vec3 dir = entity.position().subtract(entity.xo, entity.yo, entity.zo);
        if (dir.lengthSqr() > 1.0E-6) {
            dir = dir.normalize();
            state.dirX = (float) dir.x;
            state.dirY = (float) dir.y;
            state.dirZ = (float) dir.z;
        }
    }
}
