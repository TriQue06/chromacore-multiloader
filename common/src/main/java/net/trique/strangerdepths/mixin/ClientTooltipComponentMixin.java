package net.trique.strangerdepths.mixin;

import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.trique.strangerdepths.client.shimmer.ShimmerDoseBar;
import net.trique.strangerdepths.item.ShimmerDoseTooltip;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientTooltipComponent.class)
public interface ClientTooltipComponentMixin {
    @Inject(method = "create(Lnet/minecraft/world/inventory/tooltip/TooltipComponent;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;",
            at = @At("HEAD"), cancellable = true)
    private static void strangerdepths$doses(TooltipComponent tooltip, CallbackInfoReturnable<ClientTooltipComponent> cir) {
        if (tooltip instanceof ShimmerDoseTooltip doses) {
            cir.setReturnValue(new ShimmerDoseBar(doses));
        }
    }
}
