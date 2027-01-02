package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.strangerdepths.entity.GravitiumBurstEntity;
import net.trique.strangerdepths.util.Easing;

/**
 * The gravitium spell sprite: a flat 2D disc lying in the plane of the cluster's surface, blooming
 * from a speck to 8 blocks across in 10 ticks while it fades out.
 */
public class GravitiumBurstRenderer extends EntityRenderer<GravitiumBurstEntity, GravitiumBurstRenderer.State> {

    private static final RenderType GRAVITIUM = SpellPlanes.type("gravitium_spell/burst");

    public GravitiumBurstRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = Mth.clamp(state.age / GravitiumBurstEntity.GROW_TICKS, 0.0F, 1.0F);
        float size = GravitiumBurstEntity.MAX_SIZE * Easing.outCubic(t);
        // fully opaque for the first half of the bloom, gone by the time it reaches full size
        float alpha = 1.0F - Mth.clamp((state.age - GravitiumBurstEntity.GROW_TICKS * 0.5F) / (GravitiumBurstEntity.GROW_TICKS * 0.6F), 0.0F, 1.0F);
        poseStack.pushPose();
        switch (state.facing.getAxis()) {
            case Z -> poseStack.rotateDegrees(Axis.XP, 90.0F);
            case X -> poseStack.rotateDegrees(Axis.ZP, 90.0F);
            case Y -> {
            }
        }
        SpellPlanes.submit(poseStack, collector, GRAVITIUM, 0.0F, size, state.spin + state.age * 18.0F, alpha);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(GravitiumBurstEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(GravitiumBurstEntity.MAX_SIZE * 0.5);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GravitiumBurstEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getSpellAge(partialTicks);
        state.facing = entity.getFacing();
        state.spin = entity.getYRot();
    }

    public static class State extends EntityRenderState {
        public float age;
        public Direction facing = Direction.UP;
        public float spin;
    }
}
