package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.AABB;
import net.trique.strangerdepths.entity.PhoenixBoltEntity;
import net.trique.strangerdepths.util.Easing;

/**
 * A horizontal phoenix sigil that spins about the world Y axis throughout flight.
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
        float pop = Easing.outBack(Easing.progress(a, 0.0F, PhoenixBoltEntity.HOLD_TICKS), 2.0F);
        float spin = 40.0F * a;
        SpellPlanes.submit(poseStack, collector, PhoenixSpellRenderer.CROSS, -0.08F, CROSS_SIZE * pop, -(state.yRot - spin * 0.6F), 0.85F);
        SpellPlanes.submit(poseStack, collector, PhoenixSpellRenderer.CIRCLE, 0.0F, CIRCLE_SIZE * pop, -(state.yRot + spin), 1.0F);
        super.submit(state, poseStack, collector, camera);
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
        state.age = entity.getSpellAge(partialTicks);
        state.yRot = entity.getYRot();
    }
}
