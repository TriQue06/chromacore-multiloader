package net.trique.chromacore.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Hands a worn Curios stack to one of the shared accessory renderers. */
public record CurioAccessoryRenderer(Drawer drawer) implements ICurioRenderer {

    @FunctionalInterface
    public interface Drawer {
        void submit(ItemStack stack, EntityModel<?> model, PoseStack poses, SubmitNodeCollector collector, int light,
                    LivingEntityRenderState state);
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slot, PoseStack poses, SubmitNodeCollector collector, int light,
            S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yaw, float pitch) {
        this.drawer.submit(stack, parent.getModel(), poses, collector, light, state);
    }
}
