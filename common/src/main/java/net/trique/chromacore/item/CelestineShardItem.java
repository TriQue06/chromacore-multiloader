package net.trique.chromacore.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.stats.Stats;
import net.trique.chromacore.entity.CelestineOrbEntity;
import net.trique.chromacore.registry.ModSounds;
import net.trique.chromacore.registry.ModDamageTypes;
import net.trique.chromacore.registry.ModParticles;

import java.util.HashSet;
import java.util.Set;

/**
 * Celestine Shard. Right click throws a small celestine orb, the Celestine Hammer's orb at a quarter of
 * everything: size, reach, blast radius, knockback and lift (see {@link CelestineOrbEntity}). It flies as fast
 * and as far as the hammer's. Each throw uses up the shard (not in creative). Dispensers still fire the old
 * azure beam ({@link #fireAzureBeam}).
 */
public class CelestineShardItem extends Item {

    /** The shard's orb next to the hammer's. */
    public static final float ORB_SCALE = 0.25F;
    /** A quarter of the hammer's two-second cooldown. */
    public static final int COOLDOWN_TICKS = 10;

    public static final float MAGIC_DAMAGE = 3.0F;
    public static final int RANGE = 20;
    public static final double ENTITY_HIT_RADIUS = 1.2D;
    public static final float VERTICAL_KNOCKBACK_MULTIPLIER = 0.5F;
    public static final float HORIZONTAL_KNOCKBACK_MULTIPLIER = 2.0F;

    public CelestineShardItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            CelestineOrbEntity.launch(serverLevel, player, player.getLookAngle(), false, ORB_SCALE);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.CELESTINE_HAMMER_FIRE.get(),
                    SoundSource.PLAYERS, 1.2F * ORB_SCALE * 2.0F, 1.6F + player.getRandom().nextFloat() * 0.1F);
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Whether {@code player} can pay one shard: creative players always can. */
    public static boolean hasShard(Player player) {
        return player.getAbilities().instabuild || !findShard(player).isEmpty();
    }

    /** Takes one shard from {@code player}'s inventory (nothing in creative); false if there was none. */
    public static boolean consumeShard(Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        ItemStack shard = findShard(player);
        if (shard.isEmpty()) {
            return false;
        }
        shard.shrink(1);
        return true;
    }

    private static ItemStack findShard(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof CelestineShardItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Dispenser beam: fires from {@code source} along {@code direction}; {@code shooter} may be null. */
    public static void fireAzureBeam(ServerLevel level, Vec3 source, Vec3 direction, Entity shooter) {
        level.playSound(null, source.x, source.y, source.z,
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 4.0F, 1.0F);
        level.playSound(null, source.x, source.y, source.z,
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 4.0F, 1.0F);
        level.playSound(null, source.x, source.y, source.z,
                SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 4.0F, 1.0F);

        Vec3 toTarget = direction.normalize().scale(RANGE);
        Vec3 dir = toTarget.normalize();

        Set<Entity> hit = new HashSet<>();
        int steps = Mth.floor(toTarget.length()) + 10;
        for (int i = 1; i < steps; i++) {
            Vec3 p = source.add(dir.scale(i));

            level.sendParticles(ModParticles.AZURE_BEAM.get(),
                    p.x, p.y, p.z,
                    1, 0, 0, 0, 0);

            BlockPos bp = BlockPos.containing(p);
            AABB box = new AABB(bp).inflate(ENTITY_HIT_RADIUS);
            hit.addAll(level.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != shooter));
        }

        for (Entity e : hit) {
            if (e instanceof LivingEntity living) {

                living.hurtServer(level, ModDamageTypes.source(level, ModDamageTypes.AZURE_BEAM, null, shooter), MAGIC_DAMAGE);

                double resist = living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                double vertical = VERTICAL_KNOCKBACK_MULTIPLIER * (1.0 - resist);
                double horizontal = HORIZONTAL_KNOCKBACK_MULTIPLIER * (1.0 - resist);
                living.push(dir.x * horizontal, dir.y * vertical, dir.z * horizontal);
            }
        }
    }
}
