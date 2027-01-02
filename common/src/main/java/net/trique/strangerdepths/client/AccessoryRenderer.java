package net.trique.strangerdepths.client;

import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.GeoObjectRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.trique.strangerdepths.Constants;

/**
 * Draws a worn accessory with its GeckoLib model, animation and textures/geckolib texture, all named {@code name}.
 * Curios (NeoForge) and Trinkets (Fabric) both call {@link #submit}.
 */
public abstract class AccessoryRenderer<T extends Item & GeoItem> {

    protected final GeoObjectRenderer<T, ItemStack, GeoRenderState> renderer;
    private final Class<T> itemClass;

    protected AccessoryRenderer(String name, Class<T> itemClass) {
        this.itemClass = itemClass;
        this.renderer = new GeoObjectRenderer<>(new AccessoryModel<T>(name)) {
            /** Every worn stack has its own synced id, so players do not share one animation. */
            @Override
            public long getInstanceId(T item, ItemStack stack) {
                return GeoItem.getId(stack);
            }
        };
    }

    /** Moves the pose from the entity's origin to where the accessory's model is drawn. */
    protected abstract void moveToBody(HumanoidModel<?> body, PoseStack poseStack);

    /** {@code poseStack} is the entity model's pose, as in a render layer. */
    public void submit(ItemStack stack, EntityModel<?> model, PoseStack poseStack, SubmitNodeCollector collector, int light,
                       LivingEntityRenderState state) {
        if (state.isInvisible || !this.itemClass.isInstance(stack.getItem()) || !(model instanceof HumanoidModel<?> body)) {
            return;
        }
        poseStack.pushPose();
        this.moveToBody(body, poseStack);
        Minecraft minecraft = Minecraft.getInstance();
        this.renderer.performRenderPass(this.itemClass.cast(stack.getItem()), stack, poseStack, collector,
                minecraft.gameRenderer.gameRenderState().levelRenderState.cameraRenderState, light,
                minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        poseStack.popPose();
    }

    private static class AccessoryModel<T extends GeoItem> extends GeoModel<T> {

        private final Identifier model;
        private final Identifier texture;

        private AccessoryModel(String name) {
            this.model = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
            this.texture = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/geckolib/" + name + ".png");
        }

        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return this.model;
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return this.texture;
        }

        @Override
        public Identifier getAnimationResource(T item) {
            return this.model;
        }
    }
}
