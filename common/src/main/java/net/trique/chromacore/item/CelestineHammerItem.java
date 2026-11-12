package net.trique.chromacore.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.trique.chromacore.entity.CelestineOrbEntity;
import net.trique.chromacore.entity.CelestineSpellEntity;
import net.trique.chromacore.registry.ModSounds;

/**
 * Celestine Hammer. Hold right click: the hammer is drawn back like a bow and gathers power for {@link #CHARGE_TICKS}
 * ticks (one second) with a rising charge sound and celestine light drawn into its head; the moment
 * it is full it fires itself, launching a big celestine orb straight where the wielder is looking.
 * Letting go before that cancels the shot.
 */
public class CelestineHammerItem extends Item {

    public static final int CHARGE_TICKS = 20;
    private static final int COOLDOWN_TICKS = 40;

    public CelestineHammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.CELESTINE_HAMMER_CHARGE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CHARGE_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // drawn back towards the wielder, like a bow being pulled
        return ItemUseAnimation.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            this.chargeParticles(level, user, CHARGE_TICKS - ticksRemaining);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server) {
            CelestineOrbEntity.launch(server, user);
            level.playSound(null, user.getX(), user.getY(), user.getZ(),
                    ModSounds.CELESTINE_HAMMER_FIRE.get(), SoundSource.PLAYERS, 1.2F, 0.95F + user.getRandom().nextFloat() * 0.1F);
            if (user instanceof Player player) {
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                player.awardStat(Stats.ITEM_USED.get(this));
            }
            user.swing(user.getUsedItemHand(), SwingAnimation.DEFAULT, true);
        }
        return stack;
    }

    /** Celestine light drawn in towards the drawn-back hammer head, faster as the charge fills. */
    private void chargeParticles(Level level, LivingEntity user, int ticksUsing) {
        RandomSource random = user.getRandom();
        Vec3 look = user.getViewVector(1.0F);
        Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
        if (right.lengthSqr() < 1.0E-4) {
            right = new Vec3(1.0, 0.0, 0.0);
        }
        right = right.normalize();
        Vec3 up = right.cross(look).normalize();
        boolean rightHand = (user.getUsedItemHand() == InteractionHand.MAIN_HAND) == (user.getMainArm() == HumanoidArm.RIGHT);
        Vec3 head = user.getEyePosition()
                .add(look.scale(0.75))
                .add(right.scale(rightHand ? 0.2 : -0.2))
                .add(up.scale(-0.1));
        float charge = (float) ticksUsing / CHARGE_TICKS;
        int count = 2 + Math.round(charge * 4);
        for (int i = 0; i < count; i++) {
            Vec3 n = new Vec3(random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5).normalize();
            double r = 1.0 + random.nextDouble() * 0.6;
            Vec3 p = head.add(n.scale(r));
            double speed = 0.12 + charge * 0.12;
            level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, -n.x * r * speed, -n.y * r * speed, -n.z * r * speed);
        }
        int color = CelestineSpellEntity.PALETTE[2 + random.nextInt(CelestineSpellEntity.PALETTE.length - 2)];
        level.addParticle(new DustParticleOptions(color, 1.0F + charge), head.x, head.y, head.z, 0.0, 0.0, 0.0);
    }
}
