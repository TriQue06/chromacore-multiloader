package net.trique.chromacore.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Shimmer: the drinker loses hold of the power mid-gulp and crushes the bottle in their fist. No
 * empty bottle comes back; instead glass shards and purple shimmer spray out of the hand (the
 * shattering sound and the gulp come from the item's consumable component).
 */
public class ShimmerItem extends Item {

    public static final int DRINK_EFFECT_DURATION = 90 * 20;

    public static int doses(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getIntOr("shimmer_doses", 3), 1, 3);
    }

    public static boolean consumeDose(net.minecraft.world.entity.player.Player player) {
        int selected = -1;
        int lowest = 4;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack candidate = player.getInventory().getItem(slot);
            if (candidate.getItem() instanceof ShimmerItem && doses(candidate) < lowest) {
                selected = slot;
                lowest = doses(candidate);
            }
        }
        if (selected >= 0) {
            int i = selected;
            ItemStack stack = player.getInventory().getItem(i);
            int remaining = doses(stack) - 1;
            ItemStack partial = stack.copyWithCount(1);
            stack.shrink(1);
            if (remaining > 0) {
                var tag = partial.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
                tag.putInt("shimmer_doses", remaining);
                partial.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.of(tag));
                partial.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA,
                        new net.minecraft.world.item.component.CustomModelData(java.util.List.of((float)(3 - remaining)), java.util.List.of(), java.util.List.of(), java.util.List.of()));
                if (stack.isEmpty()) player.getInventory().setItem(i, partial);
                else player.getInventory().placeItemBackInInventory(partial, net.minecraft.util.Prediction.SERVER_ONLY);
            } else {
                player.level().playSound(null, player.blockPosition(),
                        net.trique.chromacore.registry.ModSounds.SHIMMER_GULP.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
                player.level().playSound(null, player.blockPosition(),
                        net.minecraft.sounds.SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
            }
            return true;
        }
        return false;
    }

    @Override
    public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack stack) {
        return java.util.Optional.of(new ShimmerDoseTooltip(doses(stack)));
    }
    private static final int[] SPRAY = {0x9A3FD8, 0xB878E0, 0xD9A6F5, 0x6A1FA8};

    public ShimmerItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        InteractionHand hand = user.getUsedItemHand();
        ItemStack result = super.finishUsingItem(stack, level, user);
        if (level instanceof ServerLevel server) {
            shatter(server, user, hand);
        }
        return result;
    }

    private static void shatter(ServerLevel level, LivingEntity user, InteractionHand hand) {
        Vec3 look = user.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
        right = right.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
        boolean rightHand = (hand == InteractionHand.MAIN_HAND) == (user.getMainArm() == HumanoidArm.RIGHT);
        double scale = user.getScale();
        Vec3 fist = user.getEyePosition()
                .add(look.scale(0.45 * scale))
                .add(right.scale((rightHand ? 0.32 : -0.32) * scale))
                .add(0.0, -0.3 * scale, 0.0);

        RandomSource random = user.getRandom();
        ItemParticleOption glass = new ItemParticleOption(ParticleTypes.ITEM, Items.GLASS);
        ItemParticleOption bottle = new ItemParticleOption(ParticleTypes.ITEM, Items.GLASS_BOTTLE);
        for (int i = 0; i < 28; i++) {
            Vec3 v = burst(random, look, 0.18 + random.nextDouble() * 0.22);
            level.sendParticles(i % 3 == 0 ? bottle : glass, fist.x, fist.y, fist.z, 0, v.x, v.y + 0.08, v.z, 1.0);
        }
        for (int i = 0; i < 18; i++) {
            Vec3 v = burst(random, look, 0.6);
            int color = SPRAY[random.nextInt(SPRAY.length)];
            level.sendParticles(new DustParticleOptions(color, 1.0F + random.nextFloat() * 0.6F),
                    fist.x + v.x, fist.y + v.y, fist.z + v.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        level.sendParticles(ParticleTypes.CRIT, fist.x, fist.y, fist.z, 10, 0.1, 0.1, 0.1, 0.35);
    }

    /** A random direction biased forwards (away from the face), times {@code speed}. */
    private static Vec3 burst(RandomSource random, Vec3 look, double speed) {
        Vec3 r = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
        if (r.lengthSqr() < 1.0E-4) {
            r = look;
        }
        return r.normalize().add(look.scale(0.6)).normalize().scale(speed);
    }
}
