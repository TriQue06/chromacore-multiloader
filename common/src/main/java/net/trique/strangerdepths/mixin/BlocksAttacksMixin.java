package net.trique.strangerdepths.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.trique.strangerdepths.item.CelestineShieldItem;
import net.trique.strangerdepths.registry.ModItems;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlocksAttacks.class)
public class BlocksAttacksMixin {
    @Inject(method = "hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;F)V",
            at = @At("HEAD"), require = 0)
    private void strangerdepths$onBlockedHit(Level level, ItemStack shield, LivingEntity defender, InteractionHand hand,
                                         float blockedDamage, CallbackInfo ci) {
        if (level instanceof ServerLevel server) {
            CelestineShieldItem.onBlockedHit(server, defender, shield, blockedDamage);
        }
    }

    @Inject(method = "hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;FI)V",
            at = @At("HEAD"), require = 0, remap = false)
    private void strangerdepths$onNeoForgeBlockedHit(Level level, ItemStack shield, LivingEntity defender, InteractionHand hand,
                                                 float blockedDamage, int shieldDamage, CallbackInfo ci) {
        if (level instanceof ServerLevel server) {
            CelestineShieldItem.onBlockedHit(server, defender, shield, blockedDamage);
        }
    }

    @Redirect(method = "disable", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/ItemStack;I)V"))
    private void strangerdepths$skipCreativeShieldCooldown(ItemCooldowns cooldowns, ItemStack shield, int ticks,
                                                        ServerLevel level, LivingEntity defender, float duration,
                                                        ItemStack blockingItem) {
        if (!(defender instanceof Player player && player.isCreative() && shield.is(ModItems.CELESTINE_SHIELD.get()))) {
            cooldowns.addCooldown(shield, ticks);
        }
    }
}
