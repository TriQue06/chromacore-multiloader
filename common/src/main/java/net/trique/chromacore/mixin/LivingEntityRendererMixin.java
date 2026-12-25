package net.trique.chromacore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.trique.chromacore.client.shimmer.ShimmerAura;
import net.trique.chromacore.client.shimmer.ShimmerRenderStateAccess;
import net.trique.chromacore.effect.CalmShimmerMobEffect;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Calm shimmer on any living entity: a few slow, pale glyphs drifting around it.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void chromacore$extractShimmer(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        ShimmerRenderStateAccess access = (ShimmerRenderStateAccess) state;
        access.chromacore$setCalmShimmer(CalmShimmerMobEffect.isCalmShimmering(entity), entity.getId(), entity.tickCount + partialTicks);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL"))
    private void chromacore$shimmerAura(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        ShimmerRenderStateAccess shimmer = (ShimmerRenderStateAccess) state;
        if (!state.isInvisible && shimmer.chromacore$isCalmShimmering()) {
            ShimmerAura.submit(shimmer.chromacore$shimmerAge(), shimmer.chromacore$shimmerSeed(),
                    state.boundingBoxWidth, state.boundingBoxHeight, poseStack, collector);
        }
    }
}
