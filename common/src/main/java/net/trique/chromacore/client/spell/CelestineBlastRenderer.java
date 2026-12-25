package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.entity.CelestineBlastEntity;
import net.trique.chromacore.util.Easing;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The Celestine Hammer blast, in ticks since the explosion:
 *
 * <pre>
 *  0 ..  8  FLASH     a blinding core of celestine energy swells to 7 blocks across and burns out
 *  0 .. 13  SHOCKWAVE a glassy sphere races out to 22 blocks across, only its rim really visible;
 *                     two flat rings sweep outwards along the ground plane (the second one later, slower)
 *  0 .. 40  SPELL     the celestine rune circle blooms in with a fast spin, rune rings appear above
 *                     and below, counter-rotating; they spin down, then swell and fade away
 * </pre>
 */
public class CelestineBlastRenderer extends EntityRenderer<CelestineBlastEntity, CelestineBlastRenderer.State> {

    private static final RenderType CIRCLE = SpellPlanes.type("celestine_spell/circle");
    private static final RenderType RUNES = SpellPlanes.type("celestine_spell/runes");
    private static final RenderType RING = SpellPlanes.type("celestine_orb/shockwave");

    private static final int FLASH_COLOR = 0xD8F6FF;
    private static final int WAVE_TINT = 0xCFEFFF;

    public CelestineBlastRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.age;
        poseStack.pushPose();
        poseStack.scale(state.scale, state.scale, state.scale);
        Vector3f cam = new Vector3f((float) (camera.pos.x - state.x), (float) (camera.pos.y - state.y), (float) (camera.pos.z - state.z)).div(state.scale);

        // ---- flash core
        if (t < 8.0F) {
            float f = t / 8.0F;
            float radius = 0.6F + 2.9F * Easing.outCubic(Math.min(1.0F, t / 3.0F));
            float bright = 1.0F - f * f;
            Quaternionf spin = new Quaternionf().rotateY(state.seed + t * 0.4F).rotateX(0.6F);
            RenderType energy = RenderTypes.energySwirl(CelestineOrbRenderer.SWIRL_TEXTURE, (t * 0.07F) % 1.0F, (t * 0.05F) % 1.0F);
            collector.submitCustomGeometry(poseStack, energy, (pose, buffer) -> {
                CelestineSphere.draw(pose, buffer, radius, spin, cam, 2.0F, 1.0F,
                        fr -> CelestineSphere.additive(0x8FD8FF, bright));
                CelestineSphere.draw(pose, buffer, radius * 0.55F, spin, cam, 1.0F, 1.0F,
                        fr -> CelestineSphere.additive(FLASH_COLOR, bright * (1.0F - 0.4F * fr)));
            });
        }

        // ---- shockwave sphere
        if (t < 13.0F) {
            float b = t / 13.0F;
            float radius = 1.5F + 9.5F * Easing.outCubic(b);
            float fade = (float) Math.pow(1.0F - b, 1.3F);
            Quaternionf spin = new Quaternionf().rotateY(-(state.seed + t * 0.15F));
            collector.submitCustomGeometry(poseStack, CelestineOrbRenderer.SHELL, (pose, buffer) -> CelestineSphere.draw(pose, buffer, radius, spin, cam, 3.0F, 2.0F,
                    fr -> CelestineSphere.translucent(WAVE_TINT, fade * (0.05F + 0.95F * fr * fr * fr))));
        }

        // ---- shockwave rings on the horizontal plane
        this.ring(poseStack, collector, t, 0.0F, 14.0F, 2.0F, 30.0F, 0.95F, state.seed);
        this.ring(poseStack, collector, t, 3.0F, 18.0F, 1.0F, 20.0F, 0.7F, state.seed + 90.0F);

        // ---- the celestine spell
        submitRunes(poseStack, collector, CIRCLE, RUNES, state.seed, t);
        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }

    private void ring(PoseStack poseStack, SubmitNodeCollector collector, float t, float start, float duration,
                      float from, float to, float peakAlpha, float spin) {
        float b = (t - start) / duration;
        if (b <= 0.0F || b >= 1.0F) {
            return;
        }
        float size = from + (to - from) * Easing.outCubic(b);
        float alpha = peakAlpha * Math.min(1.0F, b * 8.0F) * (float) Math.pow(1.0F - b, 1.2F);
        // just under the rune circle, so the two never z-fight
        SpellPlanes.submit(poseStack, collector, RING, -0.04F - start * 0.01F, size, spin + t * 2.0F, alpha);
    }

    /**
     * The rune circle blooms in with a fast spin, rune rings appear above and below it, turning against each
     * other; they spin down, then swell and fade away. The Celestine Shield draws the same in gold.
     */
    static void submitRunes(PoseStack poseStack, SubmitNodeCollector collector, RenderType circle, RenderType runes, float seed, float t) {
        // spin: very fast at the blast, slowing down (integral of 34 * e^(-t/12) + 6)
        float spin = seed + 34.0F * 12.0F * (1.0F - (float) Math.exp(-t / 12.0F)) + 6.0F * t;
        float bloom = Easing.outBack(Mth.clamp(t / 7.0F, 0.0F, 1.0F), 1.7F);
        float out = Mth.clamp((t - 24.0F) / 14.0F, 0.0F, 1.0F);
        float swell = 1.0F + 0.5F * Easing.outCubic(out);
        float alpha = 1.0F - out * out;
        if (alpha <= 0.0F) {
            return;
        }
        SpellPlanes.submit(poseStack, collector, circle, 0.0F, 15.0F * bloom * swell, spin, alpha);
        SpellPlanes.submit(poseStack, collector, runes, 0.02F, 10.0F * bloom * swell, -spin * 1.3F, alpha * 0.9F);
        float rings = Easing.outBack(Mth.clamp((t - 3.0F) / 7.0F, 0.0F, 1.0F), 1.7F);
        SpellPlanes.submit(poseStack, collector, runes, 2.6F, 7.5F * rings * swell, -spin * 0.8F + 30.0F, alpha * 0.85F);
        SpellPlanes.submit(poseStack, collector, runes, -2.6F, 7.5F * rings * swell, spin * 0.8F - 30.0F, alpha * 0.85F);
    }

    @Override
    protected AABB getBoundingBoxForCulling(CelestineBlastEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(16.0 * entity.getScale());
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CelestineBlastEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getSpellAge(partialTicks);
        state.seed = entity.getYRot();
        state.scale = entity.getScale();
    }

    public static class State extends EntityRenderState {
        public float age;
        public float seed;
        public float scale = 1.0F;
    }
}
