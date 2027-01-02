package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.strangerdepths.entity.PhoenixSpellEntity;
import net.trique.strangerdepths.util.Easing;

/**
 * The Phoenix spell while it sends its sigils: a phoenix circle spinning hard under the caster's feet with a flame
 * cross turning the other way beneath it. Both punch in at the cast, beat with every sigil sent, and shrink away
 * once the last one has landed.
 */
public class PhoenixSpellRenderer extends EntityRenderer<PhoenixSpellEntity, PhoenixRenderState> {

    /** Shared with the other phoenix renderers. */
    static final RenderType CIRCLE = SpellPlanes.type("phoenix_spell/circle");
    static final RenderType CROSS = SpellPlanes.type("phoenix_spell/cross");

    private static final float CIRCLE_SIZE = 4.5F;
    private static final float CROSS_SIZE = 7.0F;

    public PhoenixSpellRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(PhoenixRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float a = state.age;
        float pop = Easing.outBack(Easing.progress(a, 0.0F, 6.0F), 2.2F);
        float gone = state.outro < 0.0F ? 0.0F : Mth.clamp(state.outro / PhoenixSpellEntity.OUTRO_TICKS, 0.0F, 1.0F);
        float shrink = 1.0F - gone * gone;
        // a kick on every sigil leaving the wand
        float beat = state.dispatchAge < 0.0F ? 1.0F
                : 1.0F + 0.08F * (float) Math.exp(-state.dispatchAge / 1.6F) * (1.0F - gone);
        float spin = 24.0F * a;
        SpellPlanes.submit(poseStack, collector, CROSS, 0.05F, CROSS_SIZE * pop * shrink, -(state.yRot - spin * 0.5F), 0.9F);
        SpellPlanes.submit(poseStack, collector, CIRCLE, 0.1F, CIRCLE_SIZE * pop * shrink * beat, -(state.yRot + spin), 1.0F);
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(PhoenixSpellEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(CROSS_SIZE * 0.6, 1.0, CROSS_SIZE * 0.6);
    }

    @Override
    public PhoenixRenderState createRenderState() {
        return new PhoenixRenderState();
    }

    @Override
    public void extractRenderState(PhoenixSpellEntity entity, PhoenixRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getSpellAge(partialTicks);
        state.outro = entity.getOutroAge(partialTicks);
        state.dispatchAge = entity.getDispatchAge(partialTicks);
        state.yRot = entity.getYRot();
    }
}
