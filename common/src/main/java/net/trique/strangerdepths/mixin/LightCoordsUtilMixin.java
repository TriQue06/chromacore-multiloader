package net.trique.strangerdepths.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockAndLightGetter;
import net.trique.strangerdepths.client.EntityLight;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/** Blocks near a shining entity (see EntityLight) are drawn in its light. */
@Mixin(LightCoordsUtil.class)
public class LightCoordsUtilMixin {
    @Inject(method = "getLightCoords(Lnet/minecraft/util/LightCoordsUtil$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"), cancellable = true)
    private static void strangerdepths$addEntityLight(LightCoordsUtil.BrightnessGetter getter, BlockAndLightGetter level, BlockState state,
                                               BlockPos pos, CallbackInfoReturnable<Integer> result) {
        int light = EntityLight.lightAt(pos);
        // no light inside solid blocks, as in vanilla
        if (light > LightCoordsUtil.block(result.getReturnValue()) && !state.isSolidRender()) {
            result.setReturnValue(LightCoordsUtil.withBlock(result.getReturnValue(), light));
        }
    }
}
