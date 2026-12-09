package net.trique.chromacore.effect;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.trique.chromacore.Constants;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shimmer ("Işıltı"): the synergy of shimmerbloom dust and the purple cave mushroom.
 * Per level of shimmer (all scale linearly with it):
 * <ul>
 *   <li>size +100% (level 1 doubles you)</li>
 *   <li>block and entity interaction range +50%</li>
 *   <li>+20 max health (ten extra hearts)</li>
 *   <li>the power of Regeneration III and Strength III built in, not as separate effects (level 2: VI)</li>
 * </ul>
 * The attribute modifiers are registered in ModMobEffects (vanilla multiplies them by the level).
 * The price: every 13 seconds, after 10 calm seconds, 3 seconds of nausea. The drinker also sees
 * the world tinted purple (ShimmerOverlay).
 */
public class ShimmerMobEffect extends MobEffect {

    public static final Identifier SCALE_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.scale");
    /** Levels of the built-in Regeneration (and Strength, see ModMobEffects) per level of shimmer. */
    private static final int BOOST_PER_LEVEL = 3;
    private static final int CALM_TICKS = 200;
    private static final int NAUSEA_TICKS = 60;
    private static final int CYCLE_TICKS = CALM_TICKS + NAUSEA_TICKS;

    /** When each entity drank; the nausea cycle counts from there. */
    private static final Map<LivingEntity, Long> STARTED = Collections.synchronizedMap(new WeakHashMap<>());

    public ShimmerMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /** Attribute modifiers are synced to every tracking client, so this works client-side for any entity. */
    public static boolean isShimmering(LivingEntity entity) {
        AttributeInstance scale = entity.getAttribute(Attributes.SCALE);
        return scale != null && scale.hasModifier(SCALE_ID);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        // built-in Regeneration III per level: vanilla heals 1 every (50 >> regenAmplifier) ticks
        int regenAmplifier = BOOST_PER_LEVEL * (amplifier + 1) - 1;
        int interval = Math.max(1, 50 >> Math.min(regenAmplifier, 30));
        if (entity.tickCount % interval == 0 && entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }

        // 10 s calm, 3 s nausea, repeat (counted from the drink)
        long elapsed = level.getGameTime() - STARTED.computeIfAbsent(entity, e -> level.getGameTime());
        if (elapsed > 0 && elapsed % CYCLE_TICKS == CALM_TICKS) {
            entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, NAUSEA_TICKS, 0, false, false, true));
        }
        return true;
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        STARTED.put(entity, entity.level().getGameTime());
    }
}
