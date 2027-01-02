package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.SlotContext;

/** Hands a worn Curios stack to one of the shared accessory renderers. */
public record CurioAccessoryRenderer(AccessoryRenderer<?> renderer) implements ICurioRenderer {

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slot, PoseStack poseStack, SubmitNodeCollector collector, int light,
            S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yaw, float pitch) {
        this.renderer.submit(stack, parent.getModel(), poseStack, collector, light, state);
    }
}
