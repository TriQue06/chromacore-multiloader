package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.trique.strangerdepths.Constants;

/**
 * The glow of whoever bears Yashar Mesmerize: their own model drawn again a few times, a little bigger each time, in the
 * pulsing green of a Yashar Eye. It is the technique of the charged creeper, so it does not show through walls.
 */
public final class YasharGlow {

    /** Adds its colour to what is behind it, at full brightness. */
    private static final RenderType TYPE = RenderTypes.energySwirl(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/misc/yashar_glow.png"), 0.0F, 0.0F);
    /** How big each layer is, compared with the model, and how bright. */
    private static final float[] SIZES = {1.02F, 1.08F, 1.15F};
    private static final float[] BRIGHTNESS = {0.24F, 0.16F, 0.09F};
    /** Where a model's feet are in its own space, which is upside down. */
    private static final float FEET = 1.501F;

    private YasharGlow() {
    }

    /** Called with the pose the entity's own model was drawn with. */
    public static <S extends LivingEntityRenderState> void submit(EntityModel<? super S> model, S state, int color,
                                                                  PoseStack poseStack, SubmitNodeCollector collector) {
        float pulse = 0.8F + 0.2F * Mth.sin(state.ageInTicks * 0.12F);
        float middle = FEET - state.boundingBoxHeight / state.scale * 0.5F;
        for (int layer = 0; layer < SIZES.length; layer++) {
            float size = SIZES[layer];
            poseStack.pushPose();
            poseStack.translate(0.0F, middle, 0.0F);
            poseStack.scale(size, size, size);
            poseStack.translate(0.0F, -middle, 0.0F);
            collector.order(1).submitModel(model, state, poseStack, TYPE, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    ARGB.scaleRGB(ARGB.opaque(color), BRIGHTNESS[layer] * pulse), null, 0);
            poseStack.popPose();
        }
    }

    /** What the render state of every living entity remembers; see LivingEntityRenderStateMixin. */
    public interface StateAccess {

        /** The colour to glow in, or 0. */
        int strangerdepths$yasharGlow();

        void strangerdepths$setYasharGlow(int color);
    }
}
