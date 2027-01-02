package net.trique.strangerdepths.item;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.CelestineShieldBurstEntity;
import net.trique.strangerdepths.registry.ModItems;

/**
 * Blocks incoming attacks and releases a golden Celestine blast from the defender's position.
 */
public class CelestineShieldItem extends ShieldItem {

    /** Limit bursts in survival when several hits arrive at once. */
    private static final int RETALIATE_COOLDOWN = 10;
    private static final String BURST_TICK = "celestine_shield_burst_tick";
    private static final Map<LivingEntity, Long> LAST_BURST = Collections.synchronizedMap(new WeakHashMap<>());

    public CelestineShieldItem(Properties properties) {
        super(properties);
    }

    /** Creative players can block without a shard. */
    public static boolean canBlock(LivingEntity defender) {
        return defender instanceof Player player
                && ItemFuel.has(player, ModItems.CELESTINE_SHARD.get());
    }

    /**
     * Preview the block in creative, where invulnerability can skip the normal blocking path.
     */
    public static void onCreativeHit(ServerLevel level, Player defender, DamageSource source, float damage) {
        ItemStack shield = defender.getItemBlockingWith();
        if (shield == null || !(shield.getItem() instanceof CelestineShieldItem) || !canBlock(defender)) {
            return;
        }
        BlocksAttacks blocks = shield.get(DataComponents.BLOCKS_ATTACKS);
        if (blocks == null || blocks.bypassedBy().map(set -> set.contains(source.typeHolder())).orElse(false)) {
            return;
        }
        if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) {
            return;
        }
        double angle = 0.0;
        Vec3 from = source.getSourcePosition();
        if (from != null) {
            Vec3 view = Vec3.directionFromRotation(0.0F, defender.getYRot());
            Vec3 to = from.subtract(defender.position());
            angle = Math.acos(Math.clamp(new Vec3(to.x, 0.0, to.z).normalize().dot(view), -1.0, 1.0));
        }
        if (damage > 0.0F && blocks.resolveBlockedDamage(source, damage, angle) > 0.0F) {
            releaseBurst(level, defender, shield);
        }
    }

    public static void onBlockedHit(ServerLevel level, LivingEntity defender, ItemStack shield, float blockedDamage) {
        if (blockedDamage > 0.0F && shield.getItem() instanceof CelestineShieldItem
                && defender instanceof Player player && !player.isCreative()) {
            releaseBurst(level, player, shield);
        }
    }

    private static void releaseBurst(ServerLevel level, Player defender, ItemStack shield) {
        long now = level.getGameTime();
        if (!defender.isCreative()) {
            Long last = LAST_BURST.get(defender);
            if (last != null && now - last < RETALIATE_COOLDOWN) {
                return;
            }
            if (!ItemFuel.consume(defender, ModItems.CELESTINE_SHARD.get())) {
                return;
            }
            LAST_BURST.put(defender, now);
        }
        CustomData.update(DataComponents.CUSTOM_DATA, shield, tag -> tag.putLong(BURST_TICK, now));
        CelestineShieldBurstEntity.cast(level, defender);
    }

    public static long burstTick(ItemStack shield) {
        return shield.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLongOr(BURST_TICK, -1L);
    }
}
