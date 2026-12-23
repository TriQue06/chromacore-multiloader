package net.trique.chromacore.client;

import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.trique.chromacore.item.ShimmerCapsuleItem;

/** Each equipped stack uses its synced GeckoLib ID, including on other players. */
public class ShimmerCapsuleRenderer {
    private final GeoObjectRenderer<ShimmerCapsuleItem, ItemStack, GeoRenderState> renderer;

    public ShimmerCapsuleRenderer() {
        String name = "shimmer_capsule";
        renderer = new GeoObjectRenderer<>(new GeoModel<ShimmerCapsuleItem>() {
            @Override public Identifier getModelResource(GeoRenderState state) { return id(name); }
            @Override public Identifier getTextureResource(GeoRenderState state) { return id("textures/geckolib/" + name + ".png"); }
            @Override public Identifier getAnimationResource(ShimmerCapsuleItem item) { return id(name); }
        }) {
            @Override public long getInstanceId(ShimmerCapsuleItem item, ItemStack stack) { return GeoItem.getId(stack); }
        };
    }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("chromacore", path); }

    /** {@code poses} is the entity model's pose, as in a render layer. */
    public void submit(ItemStack stack, EntityModel<?> model, PoseStack poses, SubmitNodeCollector collector, int light,
                       LivingEntityRenderState state) {
        if (state.isInvisible || !(stack.getItem() instanceof ShimmerCapsuleItem item)
                || !(model instanceof HumanoidModel<?> humanoid)) return;
        poses.pushPose();
        humanoid.leftArm.translateAndRotate(poses);
        poses.rotateDegrees(Axis.ZP, 180);
        // the models are built around their own origin in Blockbench; this puts that origin where
        // the old, off-centre geometry used to sit (in pixels: GeckoLib mirrors X, so its sign flips)
        poses.translate(-9 / 16.0F, -12 / 16.0F, -8 / 16.0F);
        Minecraft mc = Minecraft.getInstance();
        renderer.performRenderPass(item, stack, poses, collector,
                mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState, light,
                mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        poses.popPose();
    }
}
