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
 * Player.hurtServer returns early for creative players (and on peaceful), before LivingEntity's
 * version runs, so the Celestine Shield check is made here too. A second call in the same tick is
 * ignored by the shield's own cooldown.
 */
@Mixin(Player.class)
public abstract class PlayerBlockingMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void chromacore$celestineShieldRetaliate(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        CelestineShieldItem.onAttacked(level, (Player) (Object) this, source);
    }
}
