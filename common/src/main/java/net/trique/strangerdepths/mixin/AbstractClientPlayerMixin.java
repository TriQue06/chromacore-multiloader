package net.trique.strangerdepths.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.trique.strangerdepths.client.YasharGaze;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/** The view of a captivated player dives towards the eye, as far as the FOV Effects option allows. */
@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void strangerdepths$dive(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> result) {
        result.setReturnValue(result.getReturnValue() * Mth.lerp(effectScale, 1.0F, YasharGaze.fieldOfView()));
    }
}
