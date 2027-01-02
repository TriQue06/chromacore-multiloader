package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.Model;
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
import net.trique.strangerdepths.client.spell.SpellPlanes;
import net.trique.strangerdepths.Constants;

/**
 * The flat picture of a Yashar Eye that always faces the camera, shared by the mob and the eye a player
 * throws up. A softly pulsing glow lies over it; unlike a glowing outline it does not show through walls.
 */
final class YasharEyePicture {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/yashar_eye.png");
    /** White, coloured while drawing: a rim and halo around the eye and a shine on its iris. */
    private static final RenderType GLOW = SpellPlanes.type("yashar_eye_glow");
    /** The glow picture is 24 pixels wide, the eye 16. */
    private static final float GLOW_HALF_WIDTH = 0.5F * 24.0F / 16.0F;

    private static final Model.Simple MODEL = new Model.Simple(createLayer().bakeRoot(), RenderTypes::entityCutout);

    private YasharEyePicture() {
    }

    /** One square without depth: its front and back show the left and right half of the texture. */
    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("eye",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 16);
    }

    /**
     * Draws it around the pose's origin.
     *
     * @param size    width of the whole picture, in blocks
     * @param roll    how far it is turned on the screen, in degrees
     * @param age     drives the pulse and the drifting colour, in ticks
     * @param seed    the entity's id, so that eyes next to each other differ in colour
     * @param outline the entity's outline colour, or 0
     */
    static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                       float size, float roll, float age, int seed, int outline) {
        if (size <= 0.0F) {
            return;
        }
        poseStack.pushPose();
        poseStack.rotate(camera.orientation);
        poseStack.rotateDegrees(Axis.ZP, roll);
        // models are built upside down
        poseStack.scale(-size, -size, size);
        collector.submitModel(MODEL, Unit.INSTANCE, poseStack, TEXTURE,
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, outline);
        float pulse = 0.8F + 0.2F * Mth.sin(age * 0.12F);
        int color = ARGB.color(Math.round(pulse * 255), YasharSight.glowColor(seed, age));
        collector.submitCustomGeometry(poseStack, GLOW, (pose, buffer) -> {
            // the model is turned upside down, so +x is left and +y is down on the screen
            glowVertex(buffer, pose, GLOW_HALF_WIDTH, -GLOW_HALF_WIDTH, 0.0F, 0.0F, color);
            glowVertex(buffer, pose, GLOW_HALF_WIDTH, GLOW_HALF_WIDTH, 0.0F, 1.0F, color);
            glowVertex(buffer, pose, -GLOW_HALF_WIDTH, GLOW_HALF_WIDTH, 1.0F, 1.0F, color);
            glowVertex(buffer, pose, -GLOW_HALF_WIDTH, -GLOW_HALF_WIDTH, 1.0F, 0.0F, color);
        });
        poseStack.popPose();
    }

    private static void glowVertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int color) {
        // just in front of the eye
        buffer.addVertex(pose.pose(), x, y, 0.01F).setColor(color).setUv(u, v).setLight(LightCoordsUtil.FULL_BRIGHT);
    }
}
