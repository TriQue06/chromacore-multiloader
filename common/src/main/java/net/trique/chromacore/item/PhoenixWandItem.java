package net.trique.chromacore.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.PhoenixSpellEntity;
import net.trique.chromacore.entity.PhoenixSpellTimeline;
import net.trique.chromacore.registry.ModItems;
import net.trique.chromacore.registry.ModSounds;

/**
 * Phoenix Wand (the former Phoenix Charm). Hold right click: the arm draws the spiral for
 * {@link PhoenixSpellTimeline#CHANNEL_TICKS} ticks and the moment it is done the hold ends and the spell starts:
 * the caster gets Phoenix, then a spinning phoenix sigil flies from the wand to every friend around, nearest first,
 * one after another in quick succession, each giving Phoenix where it lands (see {@link PhoenixSpellEntity}).
 * Every cast starts a cooldown; in survival it also burns one Phoenixtone and costs durability.
 */
public class PhoenixWandItem extends Item {

    public PhoenixWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.getAbilities().instabuild && findPhoenixtone(player).isEmpty()) {
            if (!level.isClientSide()) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6F, 1.4F);
            }
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.PHOENIX_WAND_CHANNEL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return PhoenixSpellTimeline.CHANNEL_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            this.tipParticles(level, user, PhoenixSpellTimeline.CHANNEL_TICKS - ticksRemaining);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server) {
            if (user instanceof Player player && !player.getAbilities().instabuild) {
                ItemStack fuel = findPhoenixtone(player);
                if (fuel.isEmpty()) {
                    return stack;
                }
                fuel.shrink(1);
                stack.hurtAndBreak(1, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            PhoenixSpellEntity.cast(server, user);
            if (user instanceof Player player) {
                // in creative too: the cooldown is part of the spell, not a survival cost
                player.getCooldowns().addCooldown(stack, PhoenixSpellTimeline.COOLDOWN_TICKS);
                player.awardStat(Stats.ITEM_USED.get(this));
            }
            user.swing(user.getUsedItemHand(), SwingAnimation.DEFAULT, true);
        }
        return stack;
    }

    private static ItemStack findPhoenixtone(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.PHOENIXTONE.get())) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Flames trailing the wand tip along the spiral. */
    private void tipParticles(Level level, LivingEntity user, int ticksUsing) {
        RandomSource random = user.getRandom();
        float p = CelestineWandSpiral.progress(ticksUsing);
        Vec3 look = user.getViewVector(1.0F);
        Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
        if (right.lengthSqr() < 1.0E-4) {
            right = new Vec3(1.0, 0.0, 0.0);
        }
        right = right.normalize();
        Vec3 up = right.cross(look).normalize();
        boolean rightHand = (user.getUsedItemHand() == InteractionHand.MAIN_HAND) == (user.getMainArm() == HumanoidArm.RIGHT);
        double side = rightHand ? 0.35 : -0.35;
        Vec3 tip = user.getEyePosition()
                .add(look.scale(0.9))
                .add(right.scale(side + CelestineWandSpiral.x(p) * 0.9))
                .add(up.scale(-0.15 + CelestineWandSpiral.y(p) * 0.9));
        for (int i = 0; i < 2; i++) {
            int color = PhoenixSpellEntity.PALETTE[random.nextInt(PhoenixSpellEntity.PALETTE.length)];
            level.addParticle(new DustParticleOptions(color, 1.0F), tip.x, tip.y, tip.z, 0.0, 0.0, 0.0);
        }
        if (ticksUsing % 2 == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, tip.x, tip.y, tip.z,
                    (random.nextDouble() - 0.5) * 0.02, 0.02, (random.nextDouble() - 0.5) * 0.02);
        }
    }
}
