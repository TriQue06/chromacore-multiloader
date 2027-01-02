package net.trique.strangerdepths.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.trique.strangerdepths.item.CelestineShieldItem;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Creative invulnerability can skip the normal shield blocking path.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void strangerdepths$celestineShieldRetaliate(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (player.isCreative()) {
            CelestineShieldItem.onCreativeHit(level, player, source, damage);
        }
    }
}
