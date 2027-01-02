package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.item.CelestineShieldItem;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * The Celestine Shield, drawn in the vanilla shield's place and with its transforms (the item model
 * uses minecraft:item/shield as its base): the shield's handle, and where the plate would be a
 * celestine spell circle that keeps turning, so it looks like a spell held in the hand.
 */
public class CelestineShieldSpecialRenderer implements SpecialModelRenderer<Float> {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "celestine_shield");

    private static final Identifier HANDLE_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_shield/handle.png");
    private static final RenderType BLUE_SPELL = RenderTypes.text(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_spell/circle.png"));
    private static final RenderType GOLD_SPELL = RenderTypes.text(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/celestine_spell/yellow_circle.png"));

    /** The spell: 32x32 pixels (twice the modelled plate), at z = -2 (model units). */
    private static final float HALF = 16.0F / 16.0F;
    /** The spell sits 2 pixels higher than the handle's centre (model space is y-down). */
    private static final float SPELL_Y = -2.0F / 16.0F;
    private static final float PLATE_Z = -2.0F / 16.0F;
    /** Milliseconds per full turn of the spell. */
    private static final long TURN_MILLIS = 4000L;

    private final Model<Unit> handle;

    public CelestineShieldSpecialRenderer(Model<Unit> handle) {
        this.handle = handle;
    }

    /** Same layout as the vanilla shield's model space (y down), only the handle: the plate is the spell. */
    private static LayerDefinition createHandleLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("handle", CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -3.0F, -2.0F, 2.0F, 6.0F, 6.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public Float extractArgument(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        long start = CelestineShieldItem.burstTick(stack);
        if (minecraft.level == null || start < 0L) {
            return 0.0F;
        }
        float age = (float) (minecraft.level.getGameTime() - start) + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return Mth.clamp(age / 0.75F, 0.0F, 1.0F) * Mth.clamp((9.0F - age) / 5.0F, 0.0F, 1.0F);
    }

    @Override
    public void submit(Float gold, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords,
                       boolean hasFoil, int outlineColor) {
        collector.submitModel(this.handle, Unit.INSTANCE, poseStack, RenderTypes.entityCutout(HANDLE_TEXTURE),
                lightCoords, overlayCoords, -1, null, outlineColor);

        float angle = (Util.getMillis() % TURN_MILLIS) / (float) TURN_MILLIS * 360.0F;
        poseStack.pushPose();
        poseStack.translate(0.0F, SPELL_Y, PLATE_Z);
        poseStack.rotateDegrees(Axis.ZP, angle);
        if (gold < 1.0F) {
            int blue = ARGB.white(1.0F - gold);
            collector.submitCustomGeometry(poseStack, BLUE_SPELL, (pose, buffer) -> spellPlane(pose.pose(), buffer, blue));
        }
        if (gold > 0.0F) {
            int yellow = ARGB.white(gold);
            collector.submitCustomGeometry(poseStack, GOLD_SPELL, (pose, buffer) -> spellPlane(pose.pose(), buffer, yellow));
        }
        poseStack.popPose();
    }

    /** The spell circle on the plate, visible from both sides, always glowing. */
    private static void spellPlane(Matrix4f pose, VertexConsumer buffer, int color) {
        int light = LightCoordsUtil.FULL_BRIGHT;
        float h = HALF;
        buffer.addVertex(pose, -h, -h, 0.0F).setColor(color).setUv(0.0F, 0.0F).setLight(light);
        buffer.addVertex(pose, -h, h, 0.0F).setColor(color).setUv(0.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, h, h, 0.0F).setColor(color).setUv(1.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, h, -h, 0.0F).setColor(color).setUv(1.0F, 0.0F).setLight(light);

        buffer.addVertex(pose, h, -h, 0.0F).setColor(color).setUv(1.0F, 0.0F).setLight(light);
        buffer.addVertex(pose, h, h, 0.0F).setColor(color).setUv(1.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, -h, h, 0.0F).setColor(color).setUv(0.0F, 1.0F).setLight(light);
        buffer.addVertex(pose, -h, -h, 0.0F).setColor(color).setUv(0.0F, 0.0F).setLight(light);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        // the plate's corners and the back of the handle
        for (float x : new float[] {-HALF, HALF}) {
            for (float y : new float[] {-HALF, HALF}) {
                output.accept(new Vector3f(x, y + SPELL_Y, PLATE_Z));
            }
        }
        output.accept(new Vector3f(0.0F, 0.0F, 4.0F / 16.0F));
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<Float> {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public CelestineShieldSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            ModelPart root = createHandleLayer().bakeRoot();
            return new CelestineShieldSpecialRenderer(new Model<Unit>(root, RenderTypes::entityCutout) {
            });
        }
    }
}
