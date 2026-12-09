package net.trique.chromacore.client;

import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.trique.chromacore.item.YasharVisorItem;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws the Yashar Visor on the wearer's head. The Blockbench model has its origin at the bottom centre of the
 * head (front face at z = -4, like a player head); it is lifted to eye height and set just in front of the face.
 * Its green pixels are emissive (GeckoLib's glowmask layer).
 */
public class YasharVisorRenderer implements ICurioRenderer {

    /** Model pixels the visor is moved by from the neck joint: up to the eyes, forward onto the face. */
    private static final float LIFT = 2.0F;
    private static final float FORWARD = 1.0F;

    private final GeoObjectRenderer<YasharVisorItem, ItemStack, GeoRenderState> renderer;

    public YasharVisorRenderer() {
        this.renderer = new GeoObjectRenderer<>(new GeoModel<YasharVisorItem>() {
            @Override public Identifier getModelResource(GeoRenderState state) { return id("yashar_visor"); }
            @Override public Identifier getTextureResource(GeoRenderState state) { return id("textures/geckolib/yashar_visor.png"); }
            @Override public Identifier getAnimationResource(YasharVisorItem item) { return id("yashar_visor"); }
        }) {
            @Override public long getInstanceId(YasharVisorItem item, ItemStack stack) { return GeoItem.getId(stack); }
        };
        // the green lenses glow in the dark: yashar_visor_glowmask.png holds just those pixels
        this.renderer.withRenderLayer(AutoGlowingGeoLayer::new);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("chromacore", path);
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slot, PoseStack poses, SubmitNodeCollector collector, int light,
            S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yaw, float pitch) {
        if (state.isInvisible || !(stack.getItem() instanceof YasharVisorItem item)
                || !(parent.getModel() instanceof HumanoidModel<?> humanoid)) {
            return;
        }
        poses.pushPose();
        humanoid.head.translateAndRotate(poses);
        // entity models point y down; GeckoLib models point y up
        poses.rotateDegrees(Axis.ZP, 180);
        // GeoObjectRenderer moves the model by (0.5, 0.51, 0.5) to centre it in a block; take that back, then
        // put the model's origin (the bottom centre of the head) at the neck joint, lifted and pushed forward
        poses.translate(-0.5F, -0.51F + LIFT / 16.0F, -0.5F - FORWARD / 16.0F);
        Minecraft mc = Minecraft.getInstance();
        this.renderer.performRenderPass(item, stack, poses, collector,
                mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState, light,
                mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        poses.popPose();
    }
}
