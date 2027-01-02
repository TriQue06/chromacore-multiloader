package net.trique.strangerdepths.item;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.registry.ModSounds;
import net.trique.strangerdepths.util.HandPosition;

/**
 * Shimmer: the drinker loses hold of the power mid-gulp and crushes the bottle in their fist. No
 * empty bottle comes back; instead glass shards and purple shimmer spray out of the hand (the
 * shattering sound and the gulp come from the item's consumable component).
 */
public class ShimmerItem extends Item {

    public static final int DRINK_EFFECT_DURATION = 90 * 20;
    /** A full bottle holds this many doses for the Shimmer Capsule. */
    public static final int MAX_DOSES = 3;
    private static final String DOSES_TAG = "shimmer_doses";
    private static final int[] SPRAY = {0x9A3FD8, 0xB878E0, 0xD9A6F5, 0x6A1FA8};

    public ShimmerItem(Properties properties) {
        super(properties);
    }

    /** How many doses are left in a bottle. */
    public static int doses(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Math.clamp(tag.getIntOr(DOSES_TAG, MAX_DOSES), 1, MAX_DOSES);
    }

    /** Takes one dose from the player's emptiest bottle. Returns false if they carry none. */
    public static boolean consumeDose(Player player) {
        Inventory inventory = player.getInventory();
        int slot = findEmptiestBottle(inventory);
        if (slot < 0) {
            return false;
        }
        ItemStack bottles = inventory.getItem(slot);
        ItemStack opened = bottles.copyWithCount(1);
        int remaining = doses(bottles) - 1;
        bottles.shrink(1);
        if (remaining <= 0) {
            Level level = player.level();
            level.playSound(null, player.blockPosition(), ModSounds.SHIMMER_GULP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
            return true;
        }
        setDoses(opened, remaining);
        if (bottles.isEmpty()) {
            inventory.setItem(slot, opened);
        } else {
            inventory.placeItemBackInInventory(opened, Prediction.SERVER_ONLY);
        }
        return true;
    }

    private static int findEmptiestBottle(Inventory inventory) {
        int emptiest = -1;
        int fewest = MAX_DOSES + 1;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof ShimmerItem && doses(stack) < fewest) {
                emptiest = slot;
                fewest = doses(stack);
            }
        }
        return emptiest;
    }

    private static void setDoses(ItemStack stack, int doses) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(DOSES_TAG, doses));
        // the item model shows how far the bottle has been emptied
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of((float) (MAX_DOSES - doses)), List.of(), List.of(), List.of()));
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new ShimmerDoseTooltip(doses(stack)));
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
        double scale = user.getScale();
        Vec3 fist = HandPosition.fromEyes(user, 0.45 * scale, 0.32 * scale * HandPosition.side(user, hand), 0.0)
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
            int color = Util.getRandom(SPRAY, random);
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
