package net.trique.strangerdepths.client;

import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.trique.strangerdepths.item.YasharVisorItem;

/**
 * Draws the Yashar Visor on the wearer's head. The Blockbench model has its origin at the bottom centre of the
 * head (front face at z = -4, like a player head); it is lifted to eye height and set just in front of the face.
 */
public class YasharVisorRenderer extends AccessoryRenderer<YasharVisorItem> {

    /** Model pixels the visor is moved by from the neck joint: up to the eyes, forward onto the face. */
    private static final float LIFT = 2.0F;
    private static final float FORWARD = 1.0F;

    public YasharVisorRenderer() {
        super("yashar_visor", YasharVisorItem.class);
        // the green lenses glow in the dark: yashar_visor_glowmask.png holds just those pixels
        this.renderer.withRenderLayer(AutoGlowingGeoLayer::new);
    }

    @Override
    protected void moveToBody(HumanoidModel<?> body, PoseStack poseStack) {
        body.head.translateAndRotate(poseStack);
        // entity models point y down; GeckoLib models point y up
        poseStack.rotateDegrees(Axis.ZP, 180);
        // GeoObjectRenderer moves the model by (0.5, 0.51, 0.5) to centre it in a block; take that back, then
        // put the model's origin (the bottom centre of the head) at the neck joint, lifted and pushed forward
        poseStack.translate(-0.5F, -0.51F + LIFT / 16.0F, -0.5F - FORWARD / 16.0F);
    }
}
