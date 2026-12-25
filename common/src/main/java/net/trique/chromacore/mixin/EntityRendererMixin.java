package net.trique.chromacore.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.trique.chromacore.client.YasharEyeLight;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/** Mobs and players near a Yashar Eye are drawn in its light. */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "getBlockLightLevel", at = @At("RETURN"), cancellable = true)
    private void chromacore$addEyeLight(Entity entity, BlockPos pos, CallbackInfoReturnable<Integer> result) {
        int light = YasharEyeLight.lightAt(pos);
        if (light > result.getReturnValue()) {
            result.setReturnValue(light);
        }
    }
}
