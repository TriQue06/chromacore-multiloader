package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.Constants;
import net.trique.chromacore.entity.CelestineSpellEntity;
import net.trique.chromacore.entity.CelestineSpellTimeline;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws the spell's rune planes as flat 2D quads lying in the world (not camera-facing).
 *
 * Uses the "text" render type (what vanilla uses for maps in item frames): it has no directional
 * shading, so a plane looks exactly as bright from below as from above, renders full-bright,
 * keeps transparent pixels transparent, and supports fading through vertex alpha. Each plane is
 * one quad per side (the pipeline culls back faces), so seen from below it is the mirror image,
 * like a real flat sheet.
 */
public class CelestineSpellRenderer extends EntityRenderer<CelestineSpellEntity, CelestineSpellRenderState> {

    private static final RenderType CIRCLE = RenderTypes.text(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_spell/circle.png"));
    private static final RenderType RUNES = RenderTypes.text(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_spell/runes.png"));

    private final List<CelestineSpellAnimator.Layer> layers = new ArrayList<>();

    public CelestineSpellRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(CelestineSpellRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        this.layers.clear();
        CelestineSpellAnimator.collect(state.spellAge, this.layers);
        for (CelestineSpellAnimator.Layer layer : this.layers) {
            if (layer.alpha() <= 0.0F || layer.size() <= 0.0F) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(0.0F, layer.y(), 0.0F);
            poseStack.rotateDegrees(Axis.YP, -(state.yRot + layer.angle()));
            float half = layer.size() * 0.5F;
            int color = ARGB.white(Math.min(1.0F, layer.alpha()));
            collector.submitCustomGeometry(poseStack, layer.texture() == CelestineSpellAnimator.Texture.CIRCLE ? CIRCLE : RUNES,
                    (pose, buffer) -> plane(pose.pose(), buffer, half, color));
            poseStack.popPose();
        }
        super.submit(state, poseStack, collector, camera);
    }

    /** A horizontal square, both windings so it is visible from above and from below. */
    static void plane(Matrix4f pose, VertexConsumer buffer, float h, int color) {
        int light = LightCoordsUtil.FULL_BRIGHT;
        // top side (counter-clockwise seen from above)
        buffer.addVertex(pose, -h, 0.0F, -h).setColor(color).setUv(0.0F, 0.0F).setLight(light);
        buffer.addVertex(pose, -h, 0.0F, h).setColor(color).setUv(0.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, h, 0.0F, h).setColor(color).setUv(1.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, h, 0.0F, -h).setColor(color).setUv(1.0F, 0.0F).setLight(light);
        // bottom side (same quad, reversed winding)
        buffer.addVertex(pose, h, 0.0F, -h).setColor(color).setUv(1.0F, 0.0F).setLight(light);
        buffer.addVertex(pose, h, 0.0F, h).setColor(color).setUv(1.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, -h, 0.0F, h).setColor(color).setUv(0.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, -h, 0.0F, -h).setColor(color).setUv(0.0F, 0.0F).setLight(light);
    }

    @Override
    protected AABB getBoundingBoxForCulling(CelestineSpellEntity entity, float partialTicks) {
        // the hitbox is tiny, the shockwaves reach 40 blocks out and the crown is 6+ blocks up
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(40.0, 1.0, 40.0)
                .expandTowards(0.0, CelestineSpellTimeline.CROWN_Y + 1.0, 0.0);
    }

    @Override
    public CelestineSpellRenderState createRenderState() {
        return new CelestineSpellRenderState();
    }

    @Override
    public void extractRenderState(CelestineSpellEntity entity, CelestineSpellRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.spellAge = entity.getSpellAge(partialTicks);
        state.yRot = entity.getYRot();
    }
}
