package net.trique.strangerdepths.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.trique.strangerdepths.effect.PhoenixMobEffect;
import net.trique.strangerdepths.item.ShadowstepDaggerItem;

/** What the mod does on game events. Fabric and NeoForge each call these from their own events. */
public final class ModEvents {

    private ModEvents() {
    }

    /** Called before damage is dealt. Returns true if the hit must be cancelled. */
    public static boolean onIncomingDamage(LivingEntity target, DamageSource source, float amount) {
        // /kill always kills, Phoenix or not
        return !target.level().isClientSide() && !source.is(DamageTypes.GENERIC_KILL) && amount >= target.getHealth() && PhoenixMobEffect.tryRevive(target);
    }

    /** Called every tick for every player. */
    public static void onPlayerTick(Player player) {
        if (player.level().isClientSide()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof ShadowstepDaggerItem) {
            ShadowstepDaggerItem.endExpiredCombo(player, held);
        } else {
            ShadowstepDaggerItem.removeComboModifiers(player);
        }
    }
}
