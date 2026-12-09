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
import net.trique.chromacore.entity.YashariumSpellEntity;
import net.trique.chromacore.registry.ModItems;
import net.trique.chromacore.registry.ModSounds;

/**
 * Yasharium Wand. Hold right click: like the Celestine and Phoenix wands, the arm draws the spiral
 * for {@link #CHANNEL_TICKS} ticks with a channel sound and green sparkles at the tip, then the
 * reveal is cast: for {@link YashariumSpellEntity#REVEAL_TICKS} ticks every ore and every mob in the
 * 32x32x32 cube around the caster shows through walls to every player nearby (see
 * {@link YashariumSpellEntity}). Letting go early cancels it. Each cast uses up one yasharium (free in
 * creative); the cooldown lasts as long as the reveal.
 */
public class YashariumWandItem extends Item {

    public static final int CHANNEL_TICKS = 32;
    private static final int COOLDOWN_TICKS = YashariumSpellEntity.Kind.WAND.lifetime();

    public YashariumWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.getAbilities().instabuild && findYasharium(player).isEmpty()) {
            if (!level.isClientSide()) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 0.8F, 1.6F);
            }
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.YASHARIUM_WAND_CHANNEL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CHANNEL_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // the arm motion is custom (see the HumanoidModel / first-person mixins)
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            this.tipParticles(level, user, CHANNEL_TICKS - ticksRemaining);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server) {
            if (user instanceof Player player && !player.getAbilities().instabuild) {
                ItemStack fuel = findYasharium(player);
                if (fuel.isEmpty()) {
                    return stack;
                }
                fuel.shrink(1);
            }
            YashariumSpellEntity.castFromWand(server, user);
            if (user instanceof Player player) {
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                player.awardStat(Stats.ITEM_USED.get(this));
            }
            user.swing(user.getUsedItemHand(), SwingAnimation.DEFAULT, true);
        }
        return stack;
    }

    private static ItemStack findYasharium(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.YASHARIUM.get())) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Green sparkles trailing the wand tip along the spiral. */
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
            int color = YashariumSpellEntity.PALETTE[2 + random.nextInt(YashariumSpellEntity.PALETTE.length - 2)];
            level.addParticle(new DustParticleOptions(color, 0.9F), tip.x, tip.y, tip.z, 0.0, 0.0, 0.0);
        }
        if (ticksUsing % 4 == 0) {
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, tip.x, tip.y, tip.z, 0.0, 0.0, 0.0);
        }
    }
}
