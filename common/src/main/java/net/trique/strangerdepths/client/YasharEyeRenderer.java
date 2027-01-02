package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.trique.strangerdepths.entity.YasharEyeEntity;

/** Draws the Yashar Eye like a thrown Eye of Ender, but four times as big. */
public class YasharEyeRenderer extends EntityRenderer<YasharEyeEntity, YasharEyeRenderer.State> {

    /** A thrown Eye of Ender is drawn half a block wide. */
    private static final float SIZE = 2.0F;
    /** Ticks the eye takes to shrink away when it dies. */
    private static final float DEATH_TICKS = 6.0F;

    public YasharEyeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(YasharEyeEntity eye, State state, float partial) {
        super.extractRenderState(eye, state, partial);
        state.id = eye.getId();
        state.deathTime = eye.deathTime > 0 ? eye.deathTime + partial : 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float size = SIZE * (1.0F - Mth.clamp(state.deathTime / DEATH_TICKS, 0.0F, 1.0F));
        poseStack.pushPose();
        poseStack.translate(0.0F, state.boundingBoxHeight * 0.5F + 0.1F * Mth.sin(state.ageInTicks * 0.1F), 0.0F);
        YasharEyePicture.submit(poseStack, collector, camera, size, 0.0F, state.ageInTicks, state.id, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    public static class State extends EntityRenderState {
        public int id;
        public float deathTime;
    }
}
