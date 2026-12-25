package net.trique.chromacore.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.trique.chromacore.item.CelestineShieldItem;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "getItemBlockingWith", at = @At("RETURN"), cancellable = true)
    private void chromacore$requireShieldFuel(CallbackInfoReturnable<ItemStack> result) {
        LivingEntity defender = (LivingEntity) (Object) this;
        ItemStack shield = result.getReturnValue();
        if (shield != null && shield.getItem() instanceof CelestineShieldItem
                && !defender.level().isClientSide() && !CelestineShieldItem.canBlock(defender)) {
            result.setReturnValue(null);
        }
    }
}
