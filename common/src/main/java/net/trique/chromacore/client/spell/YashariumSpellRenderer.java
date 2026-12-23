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

/** The horizontal sigil that travels outward from a broken Yasharium ore. */
public class YashariumSpellRenderer extends EntityRenderer<YashariumSpellEntity, YashariumSpellRenderer.State> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/yasharium_spell/circle.png");
    private static final RenderType TYPE = RenderTypes.text(TEXTURE);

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
            this.sigil(poseStack, collector, size, state.seed + state.age * 18.0F, 0.85F * (1.0F - progress));
        }
    }

    private void sigil(PoseStack poseStack, SubmitNodeCollector collector, float size, float spin, float alpha) {
        if (size <= 0.01F || alpha <= 0.02F) {
            return;
        }
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, spin);
        int color = ARGB.white(alpha);
        collector.submitCustomGeometry(poseStack, TYPE, (pose, buffer) -> ShimmerGlyphs.sigil(pose.pose(), buffer, size, color));
        poseStack.popPose();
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
