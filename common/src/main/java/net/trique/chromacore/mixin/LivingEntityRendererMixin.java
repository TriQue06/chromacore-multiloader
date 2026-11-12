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
 * Shimmer on any living entity: glyph aura, and while glitching the body jitters and leaves
 * magenta/cyan afterimages (two extra translucent copies of the model, offset to each side).
 * Calm shimmer gets only a few slow, pale glyphs.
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
            at = @At("HEAD"))
    private void chromacore$shimmerJitter(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        ShimmerRenderStateAccess shimmer = (ShimmerRenderStateAccess) state;
        if (!shimmer.chromacore$isShimmering()) {
            return;
        }
        float age = shimmer.chromacore$shimmerAge();
        int seed = shimmer.chromacore$shimmerSeed();
        float glitch = ShimmerGlyphs.glitch(age, seed);
        if (glitch > 0.0F) {
            long frame = (long) age;
            float amount = 0.18F * glitch * state.scale;
            poseStack.translate((ShimmerGlyphs.unit(frame * 3L + seed) - 0.5F) * amount,
                    (ShimmerGlyphs.unit(frame * 5L + seed) - 0.5F) * amount * 0.4F,
                    (ShimmerGlyphs.unit(frame * 7L + seed) - 0.5F) * amount);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL"))
    private void chromacore$shimmerAura(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        ShimmerRenderStateAccess shimmer = (ShimmerRenderStateAccess) state;
        if (state.isInvisible) {
            return;
        }
        if (!shimmer.chromacore$isShimmering()) {
            if (shimmer.chromacore$isCalmShimmering()) {
                ShimmerAura.submitCalm(shimmer.chromacore$shimmerAge(), shimmer.chromacore$shimmerSeed(),
                        state.boundingBoxWidth, state.boundingBoxHeight, poseStack, collector);
            }
            return;
        }
        float age = shimmer.chromacore$shimmerAge();
        int seed = shimmer.chromacore$shimmerSeed();
        ShimmerAura.submit(age, seed, state.boundingBoxWidth, state.boundingBoxHeight, poseStack, collector);

        float glitch = ShimmerGlyphs.glitch(age, seed);
        if (glitch <= 0.0F) {
            return;
        }
        Identifier texture = this.getTextureLocation(state);
        float offset = 0.14F * glitch * state.scale;
        int[] colors = {ARGB.color(120, 224, 70, 255), ARGB.color(110, 70, 220, 255)};
        for (int k = 0; k < 2; k++) {
            poseStack.pushPose();
            float side = k == 0 ? 1.0F : -1.0F;
            poseStack.translate(side * offset, 0.0F, -side * offset * 0.5F);
            // same transform LivingEntityRenderer.submit applies to its model
            poseStack.scale(state.scale, state.scale, state.scale);
            this.setupRotations(state, poseStack, state.bodyRot, state.scale);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            this.scale(state, poseStack);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            collector.submitModel((Model) this.model, state, poseStack, RenderTypes.entityTranslucent(texture),
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, colors[k], null, 0);
            poseStack.popPose();
        }
    }
}
