package net.trique.chromacore.event;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.trique.chromacore.effect.PhoenixEffect;
import net.trique.chromacore.item.gear.ShadowstepDaggerItem;

/**
 * Loader bagimsiz Gemforged olay mantigi. Fabric ve NeoForge kendi olaylarindan bu metotlari cagirir.
 */
public class GemforgedEvents {

    /**
     * Gelen hasar uygulanmadan once cagrilir.
     *
     * @return Hasar iptal edilmeli (0'a indirilmeli) ise true.
     */
    public static boolean onIncomingDamage(LivingEntity target, DamageSource source, float amount) {
        return tryPhoenixRevive(target, amount);
    }

    private static boolean tryPhoenixRevive(LivingEntity target, float damage) {
        if (target.level().isClientSide() || damage < target.getHealth()) {
            return false;
        }
        return PhoenixEffect.tryRevive(target);
    }

    public static void onPlayerTick(Player player) {
        Level level = player.level();
        if (level.isClientSide()) return;

        ItemStack main = player.getMainHandItem();
        if (!(main.getItem() instanceof ShadowstepDaggerItem dagger)) {
            cleanup(player);
            return;
        }

        CustomData cd = main.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return;

        CompoundTag tag = cd.copyTag();
        long until = tag.getLongOr(ShadowstepDaggerItem.TAG_ACTIVE_UNTIL, 0L);

        if (until > 0 && level.getGameTime() > until) {
            dagger.clearCombo(player, main);
            if (!player.isCreative()) {
                player.getCooldowns().addCooldown(main, ShadowstepDaggerItem.COOLDOWN_TICKS);
            }
        }
    }

    private static void cleanup(Player player) {
        var dmg = player.getAttribute(Attributes.ATTACK_DAMAGE);
        var spd = player.getAttribute(Attributes.ATTACK_SPEED);
        if (dmg != null)
            dmg.removeModifier(ShadowstepDaggerItem.MOD_DAMAGE_ID);
        if (spd != null)
            spd.removeModifier(ShadowstepDaggerItem.MOD_SPEED_ID);
    }
}
