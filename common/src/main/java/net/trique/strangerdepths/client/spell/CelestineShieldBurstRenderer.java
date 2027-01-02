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
import net.trique.strangerdepths.entity.CelestineShieldBurstEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The shield's blast: a translucent golden sphere expands from the hit position and fades away.
 * Its far side is drawn when viewed from inside, so the defender sees the wave racing away.
 */
public class CelestineShieldBurstRenderer extends EntityRenderer<CelestineShieldBurstEntity, CelestineShieldBurstRenderer.State> {

    private static final Identifier SHELL_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_shield_burst/shell.png");
    private static final Identifier SWIRL_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_shield_burst/swirl.png");
    private static final RenderType SHELL = RenderTypes.entityTranslucentEmissive(SHELL_TEXTURE);
    private static final int SHELL_TINT = 0xFFF2C0;
    private static final int ENERGY_COLOR = 0xFFC83C;
    private static final int CORE_COLOR = 0xFFFBE0;
    private static final RenderType CIRCLE = SpellPlanes.type("celestine_spell/yellow_circle");
    private static final RenderType RUNES = SpellPlanes.type("celestine_shield_burst/runes");

    public CelestineShieldBurstRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.age;
        float fade = CelestineShieldBurstEntity.fade(t);
        if (fade > 0.01F) {
            float r = CelestineShieldBurstEntity.radius(t);
            Vector3f cam = new Vector3f((float) (camera.pos.x - state.x), (float) (camera.pos.y - state.y), (float) (camera.pos.z - state.z));

            Quaternionf energySpin = new Quaternionf().rotateZ(0.5F).rotateY(t * 0.35F);
            Quaternionf coreSpin = new Quaternionf().rotateX(0.7F).rotateY(-t * 0.5F);
            // the core shrinks back into the caster as the wall flies out
            float core = r * 0.3F * (1.0F - Mth.clamp(t / CelestineShieldBurstEntity.GROW_TICKS, 0.0F, 1.0F) * 0.6F);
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
        // the hammer blast's runes, the same size and timing, in gold
        CelestineBlastRenderer.submitRunes(poseStack, collector, CIRCLE, RUNES, state.seed, t);
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(CelestineShieldBurstEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(Math.max(CelestineShieldBurstEntity.MAX_RADIUS + 0.5, 12.0));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CelestineShieldBurstEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getSpellAge(partialTicks);
        state.seed = entity.getYRot();
    }

    public static class State extends EntityRenderState {
        public float age;
        public float seed;
    }
}
