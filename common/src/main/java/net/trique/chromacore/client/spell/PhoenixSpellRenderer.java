package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.entity.PhoenixSpellEntity;
import net.trique.chromacore.entity.PhoenixSpellTimeline;

import java.util.ArrayList;
import java.util.List;

/** Draws the Phoenix spell's circle and flame-cross planes. */
public class PhoenixSpellRenderer extends EntityRenderer<PhoenixSpellEntity, PhoenixRenderState> {

    private final List<PhoenixSpellAnimator.Layer> layers = new ArrayList<>();

    public PhoenixSpellRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(PhoenixRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        this.layers.clear();
        PhoenixSpellAnimator.collect(state.age, this.layers);
        for (PhoenixSpellAnimator.Layer layer : this.layers) {
            PhoenixPlanes.submit(poseStack, collector,
                    layer.texture() == PhoenixSpellAnimator.Texture.CIRCLE ? PhoenixPlanes.CIRCLE : PhoenixPlanes.CROSS,
                    layer.y(), layer.size(), state.yRot + layer.angle(), layer.alpha());
        }
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(PhoenixSpellEntity entity, float partialTicks) {
        // the crosses are up to 60 blocks wide and the shockwaves reach 45 blocks out
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(45.0, 1.0, 45.0)
                .expandTowards(0.0, PhoenixSpellTimeline.CROWN_Y + 1.0, 0.0);
    }

    @Override
    public PhoenixRenderState createRenderState() {
        return new PhoenixRenderState();
    }

    @Override
    public void extractRenderState(PhoenixSpellEntity entity, PhoenixRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getSpellAge(partialTicks);
        state.yRot = entity.getYRot();
    }
}
