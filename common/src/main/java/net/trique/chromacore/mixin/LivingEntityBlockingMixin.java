package net.trique.chromacore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.trique.chromacore.item.CelestineShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * When a Celestine Shield is held up against an attack, it answers with a celestine orb towards the
 * attack. Checked at the very start of hurtServer, before anything (creative invulnerability,
 * difficulty, invulnerability ticks) can stop the damage on its way to the shield.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityBlockingMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void chromacore$celestineShieldRetaliate(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        CelestineShieldItem.onAttacked(level, (LivingEntity) (Object) this, source);
    }
}
