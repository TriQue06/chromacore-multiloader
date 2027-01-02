package net.trique.strangerdepths.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.trique.strangerdepths.client.shimmer.ShimmerAura;
import net.trique.strangerdepths.client.shimmer.ShimmerRenderStateAccess;
import net.trique.strangerdepths.client.YasharGaze;
import net.trique.strangerdepths.client.YasharGlow;
import net.trique.strangerdepths.client.YasharSight;
import net.trique.strangerdepths.effect.CalmShimmerMobEffect;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Effects that show on any living entity: calm shimmer, a few slow, pale glyphs drifting around it, and the glow of
 * Yashar Mesmerize.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Shadow protected EntityModel<LivingEntityRenderState> model;

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void strangerdepths$extractShimmer(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        ShimmerRenderStateAccess access = (ShimmerRenderStateAccess) state;
        access.strangerdepths$setCalmShimmer(CalmShimmerMobEffect.isCalmShimmering(entity), entity.getId(), entity.tickCount + partialTicks);
        ((YasharGlow.StateAccess) state).strangerdepths$setYasharGlow(
                YasharGaze.isBearer(entity) ? YasharSight.glowColor(entity.getId(), entity.tickCount + partialTicks) : 0);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL"))
    private void strangerdepths$shimmerAura(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        ShimmerRenderStateAccess shimmer = (ShimmerRenderStateAccess) state;
        if (!state.isInvisible && shimmer.strangerdepths$isCalmShimmering()) {
            ShimmerAura.submit(shimmer.strangerdepths$shimmerAge(), shimmer.strangerdepths$shimmerSeed(),
                    state.boundingBoxWidth, state.boundingBoxHeight, poseStack, collector);
        }
    }

    /** Right after the entity's own model, while its pose is still set up. */
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z"))
    private void strangerdepths$yasharGlow(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        int color = ((YasharGlow.StateAccess) state).strangerdepths$yasharGlow();
        if (color != 0 && !state.isInvisible) {
            YasharGlow.submit(this.model, state, color, poseStack, collector);
        }
    }
}
