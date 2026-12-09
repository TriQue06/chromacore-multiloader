package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.Constants;
import net.trique.chromacore.entity.CelestineOrbEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The Celestine Hammer orb: a translucent blue crystal shell with a glassy, brighter rim, and inside
 * it a swirling band of celestine energy (an additive, scrolling texture, like a charged creeper's
 * aura) around a pulsing bright core. Shell and energy turn about different axes, so it never looks
 * static.
 */
public class CelestineOrbRenderer extends EntityRenderer<CelestineOrbEntity, CelestineOrbRenderer.State> {

    static final Identifier SHELL_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_orb/shell.png");
    static final Identifier SWIRL_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_orb/swirl.png");
    static final RenderType SHELL = RenderTypes.entityTranslucentEmissive(SHELL_TEXTURE);

    private static final int SHELL_TINT = 0xBFE6FF;
    private static final int ENERGY_COLOR = 0x6FC8FF;
    private static final int CORE_COLOR = 0xE6FBFF;

    public CelestineOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.age;
        float radius = CelestineOrbEntity.RADIUS * state.scale * CelestineOrbEntity.growth(t) * (1.0F + 0.03F * Mth.sin(t * 0.9F));
        Vector3f cam = new Vector3f((float) (camera.pos.x - state.x), (float) (camera.pos.y - state.y), (float) (camera.pos.z - state.z));

        // energy: swirl band + core, additive, scrolling
        float pulse = 0.8F + 0.2F * Mth.sin(t * 1.3F);
        Quaternionf energySpin = new Quaternionf().rotateZ(0.5F).rotateY(t * 0.21F);
        Quaternionf coreSpin = new Quaternionf().rotateX(0.7F).rotateY(-t * 0.33F);
        float r = radius;
        RenderType energy = RenderTypes.energySwirl(SWIRL_TEXTURE, (t * 0.031F) % 1.0F, (t * 0.017F) % 1.0F);
        collector.submitCustomGeometry(poseStack, energy, (pose, buffer) -> {
            CelestineSphere.draw(pose, buffer, r * 0.82F, energySpin, cam, 2.0F, 1.0F,
                    f -> CelestineSphere.additive(ENERGY_COLOR, pulse * (0.55F + 0.45F * (1.0F - f))));
            CelestineSphere.draw(pose, buffer, r * (0.3F + 0.04F * Mth.sin(t * 2.1F)), coreSpin, cam, 1.0F, 1.0F,
                    f -> CelestineSphere.additive(CORE_COLOR, 1.0F - 0.5F * f));
        });

        // shell: translucent glass, thicker at the silhouette
        Quaternionf shellSpin = new Quaternionf().rotateX(-0.35F).rotateY(-t * 0.08F);
        collector.submitCustomGeometry(poseStack, SHELL, (pose, buffer) -> CelestineSphere.draw(pose, buffer, r, shellSpin, cam, 1.0F, 1.0F,
                f -> CelestineSphere.translucent(SHELL_TINT, 0.5F + 0.5F * f * f)));

        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(CelestineOrbEntity entity, float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks).inflate(CelestineOrbEntity.RADIUS * entity.getScale() + 0.5);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CelestineOrbEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.getAge() + partialTicks;
        state.scale = entity.getScale();
    }

    public static class State extends EntityRenderState {
        public float age;
        public float scale = 1.0F;
    }
}
