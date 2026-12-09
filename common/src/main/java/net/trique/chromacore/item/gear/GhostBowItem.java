package net.trique.chromacore.item.gear;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.trique.chromacore.entity.GhostArrowEntity;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModItems;

/**
 * Ghost Bow: draws like a bow but fires a {@link GhostArrowEntity} that passes through blocks.
 * Uses Gravitium as ammunition (one per shot, none in creative), then goes on a short cooldown.
 */
public class GhostBowItem extends BowItem {

    public static final float BASE_DAMAGE = 3.0F;
    public static final float BONUS_MAGIC_DAMAGE = 1.0F;
    public static final int COOLDOWN_TICKS = 100;
    private static final float VELOCITY = 3.0F;
    private static final float INACCURACY = 1.0F;

    public GhostBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (findGravitium(player).isEmpty() && !player.getAbilities().instabuild) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (!(living instanceof Player player)) {
            return false;
        }
        boolean creative = player.getAbilities().instabuild;
        ItemStack ammo = findGravitium(player);
        if (ammo.isEmpty() && !creative) {
            return false;
        }

        int charge = this.getUseDuration(stack, living) - timeLeft;
        float power = BowItem.getPowerForTime(charge);
        if (power < 0.1F) {
            return false;
        }

        if (level instanceof ServerLevel server) {
            GhostArrowEntity arrow = new GhostArrowEntity(ModEntities.GHOST_ARROW.get(), player, server,
                    new ItemStack(ModItems.GRAVITIUM.get()), stack);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * VELOCITY, INACCURACY);
            arrow.setBaseDamage(BASE_DAMAGE + BONUS_MAGIC_DAMAGE);
            arrow.setCritArrow(power >= 1.0F);
            server.addFreshEntity(arrow);

            server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS,
                    1.0F, 1.0F / (server.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);

            if (!creative) {
                ammo.shrink(1);
                // damage the bow in the hand it was drawn with, not always the main hand
                stack.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    /** First Gravitium stack in the inventory (any components), or empty. */
    private static ItemStack findGravitium(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack slot = player.getInventory().getItem(i);
            if (slot.is(ModItems.GRAVITIUM.get())) {
                return slot;
            }
        }
        return ItemStack.EMPTY;
    }
}
