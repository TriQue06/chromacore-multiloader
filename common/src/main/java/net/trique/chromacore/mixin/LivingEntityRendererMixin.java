package net.trique.chromacore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import net.trique.chromacore.client.shimmer.ShimmerAura;
import net.trique.chromacore.client.shimmer.ShimmerGlyphs;
import net.trique.chromacore.client.shimmer.ShimmerRenderStateAccess;
import net.trique.chromacore.effect.CalmShimmerMobEffect;
import net.trique.chromacore.effect.ShimmerMobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Calm shimmer on any living entity: a few slow, pale glyphs drifting around it.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Shadow
    protected EntityModel<?> model;

    @Shadow
    public abstract Identifier getTextureLocation(LivingEntityRenderState state);

    @Shadow
    protected abstract void setupRotations(LivingEntityRenderState state, PoseStack poseStack, float bodyRot, float entityScale);

    @Shadow
    protected abstract void scale(LivingEntityRenderState state, PoseStack poseStack);

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void chromacore$extractShimmer(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        ShimmerRenderStateAccess access = (ShimmerRenderStateAccess) state;
        access.chromacore$setShimmer(ShimmerMobEffect.isShimmering(entity), entity.getId(), entity.tickCount + partialTicks);
        access.chromacore$setCalmShimmer(CalmShimmerMobEffect.isCalmShimmering(entity));
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL"))
    private void chromacore$shimmerAura(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        ShimmerRenderStateAccess shimmer = (ShimmerRenderStateAccess) state;
        if (!state.isInvisible && shimmer.chromacore$isCalmShimmering()) {
            ShimmerAura.submitCalm(shimmer.chromacore$shimmerAge(), shimmer.chromacore$shimmerSeed(),
                    state.boundingBoxWidth, state.boundingBoxHeight, poseStack, collector);
        }
    }
}
