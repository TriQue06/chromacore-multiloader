package net.trique.chromacore.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.trique.chromacore.entity.AmberChargeEntity;

public class AmberShardItem extends Item implements ProjectileItem {

    /** Kar topu / yumurta ile birebir ayni firlatma fizigi. */
    public static final float PROJECTILE_SHOOT_POWER = 1.5F;
    public static final int COOLDOWN_TICKS = 30;

    public AmberShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 1.2F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(AmberChargeEntity::new, serverLevel, itemStack, player,
                    0.0F, PROJECTILE_SHOOT_POWER, 1.0F);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        itemStack.consume(1, player);
        player.getCooldowns().addCooldown(itemStack, COOLDOWN_TICKS);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        return new AmberChargeEntity(level, position.x(), position.y(), position.z(), itemStack);
    }
}
