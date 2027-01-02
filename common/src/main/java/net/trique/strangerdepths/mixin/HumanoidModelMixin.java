package net.trique.strangerdepths.mixin;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.trique.strangerdepths.item.CelestineHammerItem;
import net.trique.strangerdepths.item.HammerCharge;
import net.trique.strangerdepths.item.WandItem;
import net.trique.strangerdepths.item.WandSpiral;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** Third-person: while channelling a spell wand, the arm draws the spiral in front of the body; a charging hammer is raised over the shoulder. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart head;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void strangerdepths$poseUsingArm(HumanoidRenderState state, CallbackInfo ci) {
        if (!state.isUsingItem) {
            return;
        }
        HumanoidArm arm = state.useItemHand.asArm(state.mainArm);
        if (state.getUseItemStackForArm(arm).getItem() instanceof CelestineHammerItem) {
            this.strangerdepths$raiseHammer(state, arm);
            return;
        }
        if (!(state.getUseItemStackForArm(arm).getItem() instanceof WandItem)) {
            return;
        }
        float ticks = state.ticksUsingItem;
        float p = WandSpiral.progress(ticks);
        float b = WandSpiral.blendIn(ticks);
        float dx = WandSpiral.x(p);
        float dy = WandSpiral.y(p);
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

    /** Up over the shoulder and slowly further back; the other hand joins in on the shaft unless it holds something. */
    @Unique
    private void strangerdepths$raiseHammer(HumanoidRenderState state, HumanoidArm arm) {
        boolean right = arm == HumanoidArm.RIGHT;
        float raise = HammerCharge.raise(state.ticksUsingItem);
        float draw = HammerCharge.draw(state.ticksUsingItem);
        float tremble = HammerCharge.tremble(state.ticksUsingItem) * 0.02F;
        float side = right ? 1.0F : -1.0F;
        ModelPart holding = right ? this.rightArm : this.leftArm;
        ModelPart other = right ? this.leftArm : this.rightArm;

        holding.xRot = Mth.lerp(raise, holding.xRot, -2.4F - 0.35F * draw + tremble);
        holding.yRot = Mth.lerp(raise, holding.yRot, side * -0.3F);
        holding.zRot = Mth.lerp(raise, holding.zRot, 0.0F);
        if ((right ? state.leftHandItemStack : state.rightHandItemStack).isEmpty()) {
            other.xRot = Mth.lerp(raise, other.xRot, -2.15F - 0.25F * draw + tremble);
            other.yRot = Mth.lerp(raise, other.yRot, side * 0.7F);
            other.zRot = Mth.lerp(raise, other.zRot, 0.0F);
        }
    }
}
