package net.trique.chromacore.client.spell;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.trique.chromacore.Constants;

/** The two phoenix textures, drawn as flat horizontal planes (see {@link CelestineSpellRenderer}). */
public final class PhoenixPlanes {

    public static final RenderType CIRCLE = RenderTypes.text(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/phoenix_spell/circle.png"));
    public static final RenderType CROSS = RenderTypes.text(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/phoenix_spell/cross.png"));

    private PhoenixPlanes() {
    }

    /** A horizontal plane of the given full diameter, turned by angle degrees, at height y. */
    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, RenderType type,
                              float y, float size, float angle, float alpha) {
        if (size <= 0.01F || alpha <= 0.01F) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, y, 0.0F);
        poseStack.rotateDegrees(Axis.YP, -angle);
        float half = size * 0.5F;
        int color = ARGB.white(Math.min(1.0F, alpha));
        collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> CelestineSpellRenderer.plane(pose.pose(), buffer, half, color));
        poseStack.popPose();
    }
}
