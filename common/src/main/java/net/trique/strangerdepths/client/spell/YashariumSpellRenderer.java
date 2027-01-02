package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.strangerdepths.entity.YashariumSpellEntity;

/** The horizontal sigil that travels outward from a broken Yasharium ore. */
public class YashariumSpellRenderer extends EntityRenderer<YashariumSpellEntity, YashariumSpellRenderer.State> {

    private static final RenderType CIRCLE = SpellPlanes.type("yasharium_spell/circle");

    public YashariumSpellRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.kind == YashariumSpellEntity.Kind.ORE) {
            this.submitOre(state, poseStack, collector);
        }
        super.submit(state, poseStack, collector, camera);
    }

    private void submitOre(State state, PoseStack poseStack, SubmitNodeCollector collector) {
        float progress = Mth.clamp(state.age / state.kind.buildTicks, 0.0F, 1.0F);
        if (progress < 1.0F) {
            float size = (float) (2.0 * YashariumSpellEntity.ORE_REACH * progress);
            SpellPlanes.submit(poseStack, collector, CIRCLE, 0.0F, size, state.seed + state.age * 18.0F, 0.85F * (1.0F - progress));
        }
    }

    @Override
    protected AABB getBoundingBoxForCulling(YashariumSpellEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(YashariumSpellEntity.ORE_REACH + 1.0);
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
        public YashariumSpellEntity.Kind kind = YashariumSpellEntity.Kind.ORE;
        public float age;
        public float seed;
    }
}
