package net.trique.chromacore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.trique.chromacore.registry.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ServerPlayer.class)
public class ServerPlayerGameModeMixin {
    @Inject(method = "setGameMode", at = @At("RETURN"))
    private void chromacore$clearCooldownsOnEnteringCreative(GameType mode, CallbackInfoReturnable<Boolean> result) {
        if (mode != GameType.CREATIVE || !result.getReturnValueZ()) {
            return;
        }
        ServerPlayer player = (ServerPlayer) (Object) this;
        ItemCooldowns cooldowns = player.getCooldowns();
        for (Item item : List.of(ModItems.CELESTINE_HAMMER.get(), ModItems.CELESTINE_WAND.get(),
                ModItems.CELESTINE_SHIELD.get(), ModItems.PHOENIX_WAND.get(),
                ModItems.GHOST_BOW.get(), ModItems.SHADOWSTEP_DAGGER.get())) {
            ItemStack stack = item.getDefaultInstance();
            if (cooldowns.isOnCooldown(stack)) {
                cooldowns.removeCooldown(cooldowns.getCooldownGroup(stack));
            }
        }
    }
}
