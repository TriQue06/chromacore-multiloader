package net.trique.chromacore.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.trique.chromacore.Constants;

/**
 * Calm Shimmer ("Sakin Işıltı"): what a shimmerbloom sneeze leaves behind. Shimmer without the
 * madness: no lurches, blasts or screams, just a soft blue-white glow. Built in, per level: regeneration
 * and strength as strong as vanilla Regeneration/Strength at three times its level (no separate effects),
 * and half of shimmer's growth.
 * The scale modifier doubles as the client-visible flag, like {@link ShimmerMobEffect}.
 */
public class CalmShimmerMobEffect extends MobEffect {

    public static final Identifier SCALE_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.calm_shimmer.scale");
    /** Half of shimmer's growth, per level. */
    public static final double SCALE_PER_LEVEL = ShimmerMobEffect.MAX_SCALE_BONUS * 0.5;
    private static final int GROW_TICKS = 10;

    public CalmShimmerMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static boolean isCalmShimmering(LivingEntity entity) {
        AttributeInstance scale = entity.getAttribute(Attributes.SCALE);
        return scale != null && scale.hasModifier(SCALE_ID);
    }

    private Holder<MobEffect> holder() {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        MobEffectInstance instance = entity.getEffect(this.holder());
        if (instance == null) {
            return true;
        }
        int remaining = instance.isInfiniteDuration() ? MobEffectInstance.INFINITE_DURATION : instance.getDuration();
        // built-in regeneration, as fast as vanilla Regeneration at three times this level
        int boosted = 3 * (amplifier + 1) - 1;
        int healInterval = Math.max(1, 50 >> boosted);
        if (entity.tickCount % healInterval == 0 && entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }

        double target = SCALE_PER_LEVEL * (amplifier + 1);
        if (!instance.isInfiniteDuration() && remaining <= GROW_TICKS) {
            target *= remaining / (double) GROW_TICKS; // shrink back over the last half second
        }
        resize(entity, target, SCALE_PER_LEVEL * (amplifier + 1) / GROW_TICKS);
        return true;
    }

    private static void resize(LivingEntity entity, double target, double step) {
        AttributeInstance scale = entity.getAttribute(Attributes.SCALE);
        if (scale == null) {
            return;
        }
        AttributeModifier current = scale.getModifier(SCALE_ID);
        double amount = current == null ? 0.0 : current.amount();
        double next = amount < target ? Math.min(target, amount + step) : Math.max(target, amount - step);
        // keep a sliver so the client still sees the flag until the effect really ends
        next = Math.max(next, 1.0E-4);
        if (current == null || next != amount) {
            scale.addOrUpdateTransientModifier(new AttributeModifier(SCALE_ID, next, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributes) {
        super.removeAttributeModifiers(attributes);
        AttributeInstance scale = attributes.getInstance(Attributes.SCALE);
        if (scale != null) {
            scale.removeModifier(SCALE_ID);
        }
    }
}
