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
import net.trique.chromacore.entity.ConceptBurstEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The Concept Weapon's burst: the Celestine Hammer orb's look in gold. A translucent golden shell with a bright
 * rim swells out of the caster, a swirling band of energy and a hot core inside it; once full size the whole
 * thing fades out. Seen from inside, its far side is drawn, so the caster sees the wall racing away.
 */
public class ConceptBurstRenderer extends EntityRenderer<ConceptBurstEntity, ConceptBurstRenderer.State> {

    private static final Identifier SHELL_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/concept_burst/shell.png");
    private static final Identifier SWIRL_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/concept_burst/swirl.png");
    private static final RenderType SHELL = RenderTypes.entityTranslucentEmissive(SHELL_TEXTURE);
    private static final int SHELL_TINT = 0xFFF2C0;
    private static final int ENERGY_COLOR = 0xFFC83C;
    private static final int CORE_COLOR = 0xFFFBE0;
    private static final RenderType CIRCLE = RenderTypes.text(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_spell/yellow_circle.png"));
    private static final RenderType RUNES = RenderTypes.text(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/concept_burst/runes.png"));

    public ConceptBurstRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.age;
        float fade = ConceptBurstEntity.fade(t);
        if (fade > 0.01F) {
            float r = ConceptBurstEntity.radius(t);
            Vector3f cam = new Vector3f((float) (camera.pos.x - state.x), (float) (camera.pos.y - state.y), (float) (camera.pos.z - state.z));

            Quaternionf energySpin = new Quaternionf().rotateZ(0.5F).rotateY(t * 0.35F);
            Quaternionf coreSpin = new Quaternionf().rotateX(0.7F).rotateY(-t * 0.5F);
            // the core shrinks back into the caster as the wall flies out
            float core = r * 0.3F * (1.0F - Mth.clamp(t / ConceptBurstEntity.GROW_TICKS, 0.0F, 1.0F) * 0.6F);
            RenderType energy = RenderTypes.energySwirl(SWIRL_TEXTURE, (t * 0.05F) % 1.0F, (t * 0.03F) % 1.0F);
            collector.submitCustomGeometry(poseStack, energy, (pose, buffer) -> {
                CelestineSphere.draw(pose, buffer, r * 0.9F, energySpin, cam, 3.0F, 1.0F,
                        f -> CelestineSphere.additive(ENERGY_COLOR, fade * (0.5F + 0.5F * (1.0F - f))));
                CelestineSphere.draw(pose, buffer, core, coreSpin, cam, 1.0F, 1.0F,
                        f -> CelestineSphere.additive(CORE_COLOR, fade * (1.0F - 0.5F * f)));
            });

            Quaternionf shellSpin = new Quaternionf().rotateX(-0.35F).rotateY(-t * 0.12F);
            collector.submitCustomGeometry(poseStack, SHELL, (pose, buffer) -> CelestineSphere.draw(pose, buffer, r, shellSpin, cam, 2.0F, 1.0F,
                    f -> CelestineSphere.translucent(SHELL_TINT, fade * (0.35F + 0.65F * f * f))));
        }
        this.spell(state, poseStack, collector, t);
        super.submit(state, poseStack, collector, camera);
    }

    /**
     * The Celestine Hammer blast's spell, the same size and timing, in gold: the rune circle blooms in with a fast
     * spin, rune rings appear above and below it counter-rotating, they spin down, then swell and fade away.
     */
    private void spell(State state, PoseStack poseStack, SubmitNodeCollector collector, float t) {
        float spin = state.seed + 34.0F * 12.0F * (1.0F - (float) Math.exp(-t / 12.0F)) + 6.0F * t;
        float bloom = easeOutBack(Mth.clamp(t / 7.0F, 0.0F, 1.0F));
        float out = Mth.clamp((t - 24.0F) / 14.0F, 0.0F, 1.0F);
        float swell = 1.0F + 0.5F * easeOutCubic(out);
        float alpha = 1.0F - out * out;
        if (alpha <= 0.0F) {
            return;
        }
        this.plane(poseStack, collector, CIRCLE, 0.0F, 15.0F * bloom * swell, spin, alpha);
        this.plane(poseStack, collector, RUNES, 0.02F, 10.0F * bloom * swell, -spin * 1.3F, alpha * 0.9F);
        float rings = easeOutBack(Mth.clamp((t - 3.0F) / 7.0F, 0.0F, 1.0F));
        this.plane(poseStack, collector, RUNES, 2.6F, 7.5F * rings * swell, -spin * 0.8F + 30.0F, alpha * 0.85F);
        this.plane(poseStack, collector, RUNES, -2.6F, 7.5F * rings * swell, spin * 0.8F - 30.0F, alpha * 0.85F);
    }

    private void plane(PoseStack poseStack, SubmitNodeCollector collector, RenderType type, float y, float size, float angle, float alpha) {
        if (size <= 0.01F || alpha <= 0.02F) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, y, 0.0F);
        poseStack.rotateDegrees(Axis.YP, angle);
        float half = size * 0.5F;
        int color = ARGB.white(Math.min(1.0F, alpha));
        collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> CelestineSpellRenderer.plane(pose.pose(), buffer, half, color));
        poseStack.popPose();
    }

    private static float easeOutCubic(float x) {
        float u = 1.0F - x;
        return 1.0F - u * u * u;
    }

    private static float easeOutBack(float x) {
        float c1 = 1.7F;
        float u = x - 1.0F;
        return 1.0F + (c1 + 1.0F) * u * u * u + c1 * u * u;
    }

    @Override
    protected AABB getBoundingBoxForCulling(ConceptBurstEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(Math.max(ConceptBurstEntity.MAX_RADIUS + 0.5, 12.0));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ConceptBurstEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getBurstAge(partialTicks);
        state.seed = entity.getYRot();
    }

    public static class State extends EntityRenderState {
        public float age;
        public float seed;
    }
}
