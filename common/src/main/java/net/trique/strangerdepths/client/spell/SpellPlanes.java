package net.trique.strangerdepths.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.trique.strangerdepths.Constants;
import org.joml.Matrix4f;

/**
 * Draws the spells' runes and circles: flat pictures lying in the world, not turned to the camera.
 * <p>
 * They use the "text" render type (what vanilla uses for maps in item frames): it has no directional shading,
 * so a plane is as bright from below as from above, is always fully lit, and can fade through its alpha.
 */
public final class SpellPlanes {

    private SpellPlanes() {
    }

    /** The render type for a texture under {@code textures/entity/}. */
    public static RenderType type(String texture) {
        return RenderTypes.text(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/" + texture + ".png"));
    }

    /** A horizontal plane {@code size} blocks wide at height {@code y}, turned by {@code angle} degrees. */
    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, RenderType type,
                              float y, float size, float angle, float alpha) {
        if (size <= 0.01F || alpha <= 0.01F) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, y, 0.0F);
        poseStack.rotateDegrees(Axis.YP, angle);
        int color = ARGB.white(Math.min(1.0F, alpha));
        collector.submitCustomGeometry(poseStack, type,
                (pose, buffer) -> quad(pose.pose(), buffer, size * 0.5F, 0.0F, 0.0F, 1.0F, 1.0F, color));
        poseStack.popPose();
    }

    /** One square per side, because the back of a face is not drawn; from below it is the mirror image. */
    public static void quad(Matrix4f pose, VertexConsumer buffer, float half, float u0, float v0, float u1, float v1, int color) {
        // top
        vertex(pose, buffer, -half, -half, u0, v0, color);
        vertex(pose, buffer, -half, half, u0, v1, color);
        vertex(pose, buffer, half, half, u1, v1, color);
        vertex(pose, buffer, half, -half, u1, v0, color);
        // bottom: the same corners the other way round
        vertex(pose, buffer, half, -half, u1, v0, color);
        vertex(pose, buffer, half, half, u1, v1, color);
        vertex(pose, buffer, -half, half, u0, v1, color);
        vertex(pose, buffer, -half, -half, u0, v0, color);
    }

    private static void vertex(Matrix4f pose, VertexConsumer buffer, float x, float z, float u, float v, int color) {
        buffer.addVertex(pose, x, 0.0F, z).setColor(color).setUv(u, v).setLight(LightCoordsUtil.FULL_BRIGHT);
    }
}
