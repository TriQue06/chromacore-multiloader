package net.trique.chromacore.mixin;

import net.minecraft.client.MouseHandler;
import net.trique.chromacore.client.YasharGaze;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;

/** A captivated player turns the camera heavily, while the eye drags it back. */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void chromacore$pullTowardsEye(double seconds, CallbackInfo ci) {
        YasharGaze.pull(seconds);
    }

    @ModifyArg(method = "turnPlayer", index = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private double chromacore$slowYaw(double yaw) {
        return yaw * YasharGaze.turnSpeed();
    }

    @ModifyArg(method = "turnPlayer", index = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private double chromacore$slowPitch(double pitch) {
        return pitch * YasharGaze.turnSpeed();
    }
}
