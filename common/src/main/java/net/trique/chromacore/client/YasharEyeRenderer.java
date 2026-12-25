package net.trique.chromacore.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.trique.chromacore.client.spell.SpellPlanes;
import net.trique.chromacore.Constants;
import net.trique.chromacore.entity.YasharEyeEntity;

/**
 * Draws the Yashar Eye as a flat picture that always faces the camera, like a thrown Eye of Ender but four times as big.
 * A softly pulsing glow lies over it; unlike a glowing outline it does not show through walls.
 */
public class YasharEyeRenderer extends EntityRenderer<YasharEyeEntity, YasharEyeRenderer.State> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/yashar_eye.png");
    /** White, coloured while drawing: a rim and halo around the eye and a shine on its iris. */
    private static final RenderType GLOW = SpellPlanes.type("yashar_eye_glow");
    /** The glow picture is 24 pixels wide, the eye 16. */
    private static final float GLOW_HALF_WIDTH = 0.5F * 24.0F / 16.0F;
    /** The model is one block wide; a thrown Eye of Ender is drawn half a block wide. */
    private static final float SIZE = 2.0F;
    /** Ticks the eye takes to shrink away when it dies. */
    private static final float DEATH_TICKS = 6.0F;

    private final Model.Simple model;

    public YasharEyeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        this.model = new Model.Simple(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    /** One square without depth: its front and back show the left and right half of the texture. */
    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("eye",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 16);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(YasharEyeEntity eye, State state, float partial) {
        super.extractRenderState(eye, state, partial);
        state.glowColor = YasharSight.glowColor(eye.getId(), state.ageInTicks);
        state.deathTime = eye.deathTime > 0 ? eye.deathTime + partial : 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float size = SIZE * (1.0F - Mth.clamp(state.deathTime / DEATH_TICKS, 0.0F, 1.0F));
        if (size > 0.0F) {
            poseStack.pushPose();
            poseStack.translate(0.0F, state.boundingBoxHeight * 0.5F + 0.1F * Mth.sin(state.ageInTicks * 0.1F), 0.0F);
            poseStack.rotate(camera.orientation);
            // models are built upside down
            poseStack.scale(-size, -size, size);
            collector.submitModel(this.model, Unit.INSTANCE, poseStack, TEXTURE,
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
            submitGlow(state, poseStack, collector);
            poseStack.popPose();
        }
        super.submit(state, poseStack, collector, camera);
    }

    private static void submitGlow(State state, PoseStack poseStack, SubmitNodeCollector collector) {
        float pulse = 0.8F + 0.2F * Mth.sin(state.ageInTicks * 0.12F);
        int color = ARGB.color(Math.round(pulse * 255), state.glowColor);
        collector.submitCustomGeometry(poseStack, GLOW, (pose, buffer) -> {
            // the model is turned upside down, so +x is left and +y is down on the screen
            glowVertex(buffer, pose, GLOW_HALF_WIDTH, -GLOW_HALF_WIDTH, 0.0F, 0.0F, color);
            glowVertex(buffer, pose, GLOW_HALF_WIDTH, GLOW_HALF_WIDTH, 0.0F, 1.0F, color);
            glowVertex(buffer, pose, -GLOW_HALF_WIDTH, GLOW_HALF_WIDTH, 1.0F, 1.0F, color);
            glowVertex(buffer, pose, -GLOW_HALF_WIDTH, -GLOW_HALF_WIDTH, 1.0F, 0.0F, color);
        });
    }

    private static void glowVertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int color) {
        // just in front of the eye
        buffer.addVertex(pose.pose(), x, y, 0.01F).setColor(color).setUv(u, v).setLight(LightCoordsUtil.FULL_BRIGHT);
    }

    public static class State extends EntityRenderState {
        public float deathTime;
        public int glowColor;
    }
}
