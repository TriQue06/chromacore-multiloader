package net.trique.chromacore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.trique.chromacore.item.CelestineShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Creative invulnerability can skip the normal shield blocking path.
 */
@Mixin(Player.class)
public abstract class PlayerBlockingMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void chromacore$celestineShieldRetaliate(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (player.isCreative()) {
            CelestineShieldItem.onCreativeHit(level, player, source, damage);
        }
    }
}
