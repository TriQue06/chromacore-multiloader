package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.trique.strangerdepths.item.ShimmerCapsuleItem;

/** Draws the Shimmer Capsule on the wearer's left arm. */
public class ShimmerCapsuleRenderer extends AccessoryRenderer<ShimmerCapsuleItem> {

    public ShimmerCapsuleRenderer() {
        super("shimmer_capsule", ShimmerCapsuleItem.class);
    }

    @Override
    protected void moveToBody(HumanoidModel<?> body, PoseStack poseStack) {
        body.leftArm.translateAndRotate(poseStack);
        // entity models point y down; GeckoLib models point y up
        poseStack.rotateDegrees(Axis.ZP, 180);
        // from the shoulder to the model's own origin, in pixels
        poseStack.translate(-9 / 16.0F, -12 / 16.0F, -8 / 16.0F);
    }
}
