package net.trique.chromacore.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.CelestineOrbEntity;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Celestine Shield: blocks like a shield, and every blocked attack is answered with a Celestine
 * Hammer orb sent back the way the attack came from. The orb's blast does not throw its owner.
 */
public class CelestineShieldItem extends ShieldItem {

    /** At most one orb per this many ticks, so a burst of arrows does not become a wall of blasts. */
    private static final int RETALIATE_COOLDOWN = 10;
    private static final Map<LivingEntity, Long> LAST_ORB = Collections.synchronizedMap(new WeakHashMap<>());

    public CelestineShieldItem(Properties properties) {
        super(properties);
    }

    /**
     * Called at the start of every hurt: if the defender is holding up a Celestine Shield and the
     * attack is one the shield blocks (from the front, not shield-bypassing, not a piercing arrow),
     * an orb is sent back.
     */
    public static void onAttacked(ServerLevel level, LivingEntity defender, DamageSource source) {
        ItemStack shield = defender.getItemBlockingWith();
        if (shield == null || !(shield.getItem() instanceof CelestineShieldItem)) {
            return;
        }
        BlocksAttacks blocks = shield.get(DataComponents.BLOCKS_ATTACKS);
        if (blocks == null || blocks.bypassedBy().map(set -> set.contains(source.typeHolder())).orElse(false)) {
            return;
        }
        if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) {
            return;
        }
        Vec3 from = source.getSourcePosition();
        if (from != null) {
            // the shield covers the front half, like vanilla's 90 degree blocking angle
            Vec3 view = Vec3.directionFromRotation(0.0F, defender.getYHeadRot());
            Vec3 to = from.subtract(defender.position());
            if (new Vec3(to.x, 0.0, to.z).normalize().dot(view) < 0.0) {
                return;
            }
        }
        retaliate(level, defender, source);
    }

    public static void retaliate(ServerLevel level, LivingEntity defender, DamageSource source) {
        long now = level.getGameTime();
        Long last = LAST_ORB.get(defender);
        if (last != null && now - last < RETALIATE_COOLDOWN) {
            return;
        }
        Vec3 eye = defender.getEyePosition();
        Vec3 dir;
        if (source.getEntity() != null) {
            // straight at whoever attacked (the shooter for arrows), aiming at their body
            Vec3 target = source.getEntity().position().add(0.0, source.getEntity().getBbHeight() * 0.5, 0.0);
            dir = target.subtract(eye);
        } else if (source.getSourcePosition() != null) {
            dir = source.getSourcePosition().subtract(eye);
        } else {
            dir = defender.getLookAngle();
        }
        if (dir.lengthSqr() < 1.0E-6) {
            dir = defender.getLookAngle();
        }
        LAST_ORB.put(defender, now);
        CelestineOrbEntity.launch(level, defender, dir.normalize(), true);
    }
}
