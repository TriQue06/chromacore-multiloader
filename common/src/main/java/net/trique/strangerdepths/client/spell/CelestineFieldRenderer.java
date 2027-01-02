package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.entity.CelestineFieldEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The Celestine Wand's field sphere: a faint celestine glass shell, thicker towards its silhouette,
 * with streams of celestine energy flowing over it. Both layers are translucent without depth
 * writes, so the world and entities stay visible through it, from outside and from within. At the
 * burst it swells and flashes out in a few ticks while the blast takes over.
 */
public class CelestineFieldRenderer extends EntityRenderer<CelestineFieldEntity, CelestineFieldRenderer.State> {

    private static final RenderType FLOW = RenderTypes.entityTranslucentEmissive(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_orb/field_swirl.png"));

    private static final int SHELL_TINT = 0xBFE6FF;
    private static final int FLOW_TINT = 0xD8F2FF;

    public CelestineFieldRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.age;
        float radius = CelestineFieldEntity.radius(Math.min(t, CelestineFieldEntity.BURST_TICK));
        float fade = 1.0F;
        float flash = 0.0F;
        if (t > CelestineFieldEntity.BURST_TICK) {
            float b = Mth.clamp((t - CelestineFieldEntity.BURST_TICK) / CelestineFieldEntity.BURST_ANIM_TICKS, 0.0F, 1.0F);
            radius *= 1.0F + 0.3F * (1.0F - (1.0F - b) * (1.0F - b));
            fade = 1.0F - b;
            flash = (1.0F - b) * 0.5F;
        } else {
            // a soft breathing while it holds
            radius *= 1.0F + 0.008F * Mth.sin(t * 0.35F);
        }
        if (fade <= 0.0F || radius <= 0.01F) {
            super.submit(state, poseStack, collector, camera);
            return;
        }
        Vector3f cam = new Vector3f((float) (camera.pos.x - state.x), (float) (camera.pos.y - state.y), (float) (camera.pos.z - state.z));
        float r = radius;
        float a = fade;
        float fl = flash;
        // texture density follows the size, so a small sphere is not a blur of tiny pixels
        float repeat = Math.max(1.0F, radius / 2.0F);

        Quaternionf shellSpin = new Quaternionf().rotateY(state.seed + t * 0.01F).rotateX(0.3F);
        collector.submitCustomGeometry(poseStack, CelestineOrbRenderer.SHELL, (pose, buffer) -> CelestineSphere.draw(pose, buffer, r, shellSpin, cam,
                repeat, repeat * 0.5F, f -> CelestineSphere.translucent(SHELL_TINT, a * (0.3F + fl + 0.55F * f * f))));

        Quaternionf flowSpin = new Quaternionf().rotateZ(0.4F).rotateY(-(state.seed + t * 0.02F));
        float u = t * 0.006F;
        float v = t * 0.011F;
        collector.submitCustomGeometry(poseStack, FLOW, (pose, buffer) -> CelestineSphere.draw(pose, buffer, r * 0.985F, flowSpin, cam,
                repeat * 0.75F, repeat * 0.375F, u, v, f -> CelestineSphere.translucent(FLOW_TINT, a * (0.55F + fl + 0.4F * f))));

        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(CelestineFieldEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(CelestineFieldEntity.MAX_RADIUS * 1.35);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CelestineFieldEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getSpellAge(partialTicks);
        state.seed = entity.getYRot();
    }

    public static class State extends EntityRenderState {
        public float age;
        public float seed;
    }
}
