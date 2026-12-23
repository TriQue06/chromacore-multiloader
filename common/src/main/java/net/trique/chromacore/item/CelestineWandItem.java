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
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.CelestineSpellEntity;
import net.trique.chromacore.entity.CelestineSpellTimeline;
import net.trique.chromacore.registry.ModSounds;

/**
 * Celestine Wand. Hold right click: the arm draws a spiral loop for {@link CelestineSpellTimeline#CHANNEL_TICKS}
 * ticks, then the Celestine spell is cast at the caster's feet. Letting go early cancels it. Each cast uses up
 * one Celestine Shard from the inventory (none in creative); without one the wand does not start.
 */
public class CelestineWandItem extends Item {

    public CelestineWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!CelestineShardItem.hasShard(player)) {
            if (!level.isClientSide()) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 0.8F, 1.6F);
            }
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.CELESTINE_WAND_CHANNEL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CelestineSpellTimeline.CHANNEL_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // the arm motion is custom (see the HumanoidModel / first-person mixins)
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            this.tipParticles(level, user, CelestineSpellTimeline.CHANNEL_TICKS - ticksRemaining);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server) {
            // one Celestine Shard per cast (none in creative)
            if (user instanceof Player player && !CelestineShardItem.consumeShard(player)) {
                return stack;
            }
            CelestineSpellEntity.cast(server, user);
            if (user instanceof Player player) {
                if (!player.isCreative()) {
                    player.getCooldowns().addCooldown(stack, CelestineSpellTimeline.COOLDOWN_TICKS);
                }
                player.awardStat(Stats.ITEM_USED.get(this));
            }
            user.swing(user.getUsedItemHand(), SwingAnimation.DEFAULT, true);
        }
        return stack;
    }

    /** Sparkles trailing the wand tip along the spiral, in front of the caster. */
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
            int color = CelestineSpellEntity.PALETTE[random.nextInt(CelestineSpellEntity.PALETTE.length)];
            level.addParticle(new DustParticleOptions(color, 0.9F), tip.x, tip.y, tip.z, 0.0, 0.0, 0.0);
        }
        if (ticksUsing % 3 == 0) {
            level.addParticle(ParticleTypes.END_ROD, tip.x, tip.y, tip.z,
                    (random.nextDouble() - 0.5) * 0.02, 0.01, (random.nextDouble() - 0.5) * 0.02);
        }
    }
}
