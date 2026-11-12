package net.trique.chromacore.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.trique.chromacore.item.CelestineWandSpiral;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Third-person: while channelling a spell wand, the arm draws the spiral in front of the body. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart head;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void chromacore$celestineWandSpiral(HumanoidRenderState state, CallbackInfo ci) {
        if (!state.isUsingItem) {
            return;
        }
        HumanoidArm arm = state.useItemHand.asArm(state.mainArm);
        if (!CelestineWandSpiral.isSpiralWand(state.getUseItemStackForArm(arm))) {
            return;
        }
        float ticks = state.ticksUsingItem;
        float p = CelestineWandSpiral.progress(ticks);
        float b = CelestineWandSpiral.blendIn(ticks);
        float dx = CelestineWandSpiral.x(p);
        float dy = CelestineWandSpiral.y(p);
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        ModelPart part = arm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;

        // pointing forward where the head looks, slightly raised, then offset along the spiral
        float targetX = -Mth.HALF_PI - 0.2F + this.head.xRot - dy;
        float targetY = this.head.yRot + side * (-0.08F + dx);
        float targetZ = side * 0.12F * dx;
        part.xRot = Mth.lerp(b, part.xRot, targetX);
        part.yRot = Mth.lerp(b, part.yRot, targetY);
        part.zRot = Mth.lerp(b, part.zRot, targetZ);
    }
}
