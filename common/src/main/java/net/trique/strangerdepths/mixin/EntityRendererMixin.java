package net.trique.strangerdepths.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.trique.strangerdepths.client.EntityLight;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/** Mobs and players near a shining entity (see EntityLight) are drawn in its light. */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "getBlockLightLevel", at = @At("RETURN"), cancellable = true)
    private void strangerdepths$addEntityLight(Entity entity, BlockPos pos, CallbackInfoReturnable<Integer> result) {
        int light = EntityLight.lightAt(pos);
        if (light > result.getReturnValue()) {
            result.setReturnValue(light);
        }
    }
}
