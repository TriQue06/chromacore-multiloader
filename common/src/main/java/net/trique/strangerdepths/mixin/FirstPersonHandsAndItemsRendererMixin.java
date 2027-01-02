package net.trique.strangerdepths.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.trique.strangerdepths.item.CelestineHammerItem;
import net.trique.strangerdepths.item.WandItem;
import net.trique.strangerdepths.item.WandSpiral;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * First-person: while channelling a spell wand, the wand is raised and its tip traces the same spiral.
 * A charging hammer is drawn back like a bow.
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {

    @Inject(
            method = "submitArmWithItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V")
    )
    private void strangerdepths$moveUsedItem(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks,
                                                float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight,
                                                PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci) {
        AvatarRenderState avatar = playerState.avatarRenderState;
        if (avatar == null || !avatar.isUsingItem || avatar.useItemHand != hand || state.useItemRemainingTicks <= 0
                || !(itemStack.getItem() instanceof WandItem || itemStack.getItem() instanceof CelestineHammerItem)) {
            return;
        }
        int useDuration = hand == InteractionHand.MAIN_HAND ? state.mainHandUseDuration : state.offHandUseDuration;
        float ticks = useDuration - state.useItemRemainingTicks + partialTicks;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? avatar.mainArm : avatar.mainArm.getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

        if (itemStack.getItem() instanceof CelestineHammerItem) {
            strangerdepths$drawLikeBow(poseStack, side, ticks - 1.0F);
            return;
        }

        float p = WandSpiral.progress(ticks);
        float b = WandSpiral.blendIn(ticks);
        float dx = WandSpiral.x(p);
        float dy = WandSpiral.y(p);

        poseStack.translate(side * (dx * 0.32F - 0.06F * b), dy * 0.32F + 0.1F * b, -0.12F * b);
        poseStack.rotateDegrees(Axis.XP, -20.0F * b + dy * 30.0F);
        poseStack.rotateDegrees(Axis.ZP, side * dx * 40.0F);
    }

    /** The game's own first-person bow pull; the hammer cannot use the bow animation itself, which would also pose the arms. */
    @Unique
    private static void strangerdepths$drawLikeBow(PoseStack poseStack, float side, float timeHeld) {
        poseStack.translate(side * -0.2785682F, 0.18344387F, 0.15731531F);
        poseStack.rotateDegrees(Axis.XP, -13.935F);
        poseStack.rotateDegrees(Axis.YP, side * 35.3F);
        poseStack.rotateDegrees(Axis.ZP, side * -9.785F);
        float power = timeHeld / 20.0F;
        power = Math.min((power * power + power * 2.0F) / 3.0F, 1.0F);
        if (power > 0.1F) {
            poseStack.translate(0.0F, Mth.sin((timeHeld - 0.1F) * 1.3F) * (power - 0.1F) * 0.004F, 0.0F);
        }
        poseStack.translate(0.0F, 0.0F, power * 0.04F);
        poseStack.scale(1.0F, 1.0F, 1.0F + power * 0.2F);
        poseStack.rotateDegrees(Axis.YN, side * 45.0F);
    }
}
