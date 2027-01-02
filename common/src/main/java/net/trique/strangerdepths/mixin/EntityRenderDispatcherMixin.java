package net.trique.strangerdepths.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.trique.strangerdepths.client.YasharSight;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "extractEntity", at = @At("RETURN"))
    private void strangerdepths$applyScanOutline(Entity entity, float partial, CallbackInfoReturnable<EntityRenderState> result) {
        int color = YasharSight.outlineColor(entity, partial);
        if (color != 0) {
            result.getReturnValue().outlineColor = color;
        }
    }
}
