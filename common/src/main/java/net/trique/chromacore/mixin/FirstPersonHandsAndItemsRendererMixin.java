package net.trique.chromacore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.trique.chromacore.item.CelestineWandSpiral;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** First-person: while channelling a spell wand, the wand is raised and its tip traces the same spiral. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {

    @Inject(
            method = "submitArmWithItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V")
    )
    private void chromacore$celestineWandSpiral(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks,
                                                float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight,
                                                PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci) {
        AvatarRenderState avatar = playerState.avatarRenderState;
        if (avatar == null || !avatar.isUsingItem || avatar.useItemHand != hand || state.useItemRemainingTicks <= 0
                || !CelestineWandSpiral.isSpiralWand(itemStack)) {
            return;
        }
        int useDuration = hand == InteractionHand.MAIN_HAND ? state.mainHandUseDuration : state.offHandUseDuration;
        float ticks = useDuration - state.useItemRemainingTicks + partialTicks;
        float p = CelestineWandSpiral.progress(ticks);
        float b = CelestineWandSpiral.blendIn(ticks);
        float dx = CelestineWandSpiral.x(p);
        float dy = CelestineWandSpiral.y(p);
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? avatar.mainArm : avatar.mainArm.getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

        poseStack.translate(side * (dx * 0.32F - 0.06F * b), dy * 0.32F + 0.1F * b, -0.12F * b);
        poseStack.rotateDegrees(Axis.XP, -20.0F * b + dy * 30.0F);
        poseStack.rotateDegrees(Axis.ZP, side * dx * 40.0F);
    }
}
