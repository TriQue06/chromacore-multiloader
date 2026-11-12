package net.trique.chromacore.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Echo Wand, ported from Warden Tools' Echo Staff: hold for a second to charge, release to fire a
 * warden sonic boom along the look direction. Every living thing the beam passes through takes
 * sonic damage (which ignores armor) and is knocked back. Each shot burns one Echo Shard (not in
 * creative), wears the wand and starts a cooldown.
 */
public class EchoWandItem extends Item {

    private static final float CHARGE_TICKS = 20.0F;
    private static final int COOLDOWN_TICKS = 100;
    private static final float RANGE = 20.0F;
    private static final float DAMAGE = 10.0F;
    private static final float HORIZONTAL_KNOCKBACK = 5.0F;
    private static final float VERTICAL_KNOCKBACK = 1.0F;

    public EchoWandItem(Properties properties) {
        super(properties);
    }

    /** Durability, enchantability, Echo Shard repair and the +3 melee damage the staff had. */
    public static Properties withDefaults(Properties properties) {
        return properties
                .durability(75)
                .enchantable(18)
                .repairable(Items.ECHO_SHARD)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 3.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, 0.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .build());
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.getAbilities().instabuild && findEchoShard(player).isEmpty()) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (!level.isClientSide() && this.getUseDuration(stack, user) - remainingUseTicks == 1) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, user.getSoundSource(), 3.0F, 1.0F);
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player)) {
            return false;
        }
        int charged = this.getUseDuration(stack, user) - remainingUseTicks;
        if (chargePower(charged) < 0.95F) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            ItemStack ammo = findEchoShard(player);
            boolean creative = player.getAbilities().instabuild;
            if (ammo.isEmpty() && !creative) {
                return false;
            }
            this.fire(server, player);
            if (!creative) {
                ammo.shrink(1);
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                stack.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
            }
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return true;
    }

    /** The beam: sonic boom particles every block along the look vector, then damage and knockback for all it touched. */
    private void fire(ServerLevel level, LivingEntity user) {
        level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_SONIC_BOOM, user.getSoundSource(), 5.0F, 1.0F);

        Vec3 source = user.getEyePosition();
        Vec3 direction = user.getLookAngle().normalize();
        int steps = Mth.floor(RANGE) + 7;

        Set<Entity> hit = new LinkedHashSet<>();
        for (int i = 1; i <= steps; i++) {
            Vec3 point = source.add(direction.scale(i));
            level.sendParticles(ParticleTypes.SONIC_BOOM, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0);
            // BlockPos.containing floors correctly for negative coordinates too
            AABB box = new AABB(BlockPos.containing(point)).inflate(1.0);
            hit.addAll(level.getEntities(user, box, e -> e.isAlive() && !e.isAlliedTo(user)));
        }

        DamageSource damage = level.damageSources().sonicBoom(user);
        for (Entity target : hit) {
            if (target instanceof LivingEntity living) {
                living.hurtServer(level, damage, DAMAGE);
                double resistance = 1.0 - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                living.push(direction.x * HORIZONTAL_KNOCKBACK * resistance,
                        direction.y * VERTICAL_KNOCKBACK * resistance,
                        direction.z * HORIZONTAL_KNOCKBACK * resistance);
                living.syncVelocity = true; // players simulate their own movement: send them the push too
            }
        }
    }

    private static float chargePower(int ticks) {
        float f = ticks / CHARGE_TICKS;
        f = (f * f + f * 2.0F) / 3.0F;
        return Math.min(f, 1.0F);
    }

    private static ItemStack findEchoShard(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(Items.ECHO_SHARD)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.chromacore.echo_wand.damage", (int) DAMAGE).withStyle(ChatFormatting.AQUA));
        tooltip.accept(Component.translatable("item.chromacore.echo_wand.range", (int) RANGE).withStyle(ChatFormatting.AQUA));
    }
}
