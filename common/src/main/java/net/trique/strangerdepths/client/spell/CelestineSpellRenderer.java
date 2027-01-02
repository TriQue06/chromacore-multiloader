package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.AABB;
import net.trique.strangerdepths.entity.CelestineSpellEntity;
import net.trique.strangerdepths.entity.CelestineSpellTimeline;

/** Draws the rune planes of the Celestine Wand spell; {@link CelestineSpellAnimator} decides where they are. */
public class CelestineSpellRenderer extends EntityRenderer<CelestineSpellEntity, CelestineSpellRenderer.State> {

    private static final RenderType CIRCLE = SpellPlanes.type("celestine_spell/circle");
    private static final RenderType RUNES = SpellPlanes.type("celestine_spell/runes");

    private final List<CelestineSpellAnimator.Layer> layers = new ArrayList<>();

    public CelestineSpellRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        this.layers.clear();
        CelestineSpellAnimator.collect(state.spellAge, this.layers);
        for (CelestineSpellAnimator.Layer layer : this.layers) {
            RenderType type = layer.texture() == CelestineSpellAnimator.Texture.CIRCLE ? CIRCLE : RUNES;
            SpellPlanes.submit(poseStack, collector, type, layer.y(), layer.size(), -(state.yRot + layer.angle()), layer.alpha());
        }
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(CelestineSpellEntity entity, float partialTicks) {
        // the hitbox is tiny, the shockwaves reach 40 blocks out and the crown is 6+ blocks up
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(40.0, 1.0, 40.0)
                .expandTowards(0.0, CelestineSpellTimeline.CROWN_Y + 1.0, 0.0);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CelestineSpellEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.spellAge = entity.getSpellAge(partialTicks);
        state.yRot = entity.getYRot();
    }

    public static class State extends EntityRenderState {
        /** Ticks since the spell started, including partial tick. */
        public float spellAge;
        /** Caster's yaw at cast time; the whole rune stage is turned to face it. */
        public float yRot;
    }
}
