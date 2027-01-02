package net.trique.strangerdepths.registry;

import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.effect.CalmShimmerMobEffect;
import net.trique.strangerdepths.effect.PhoenixMobEffect;
import net.trique.strangerdepths.effect.ShimmerMobEffect;
import net.trique.strangerdepths.effect.YasharMesmerizeMobEffect;
import net.trique.strangerdepths.platform.Services;

public class ModMobEffects {

    /** Every amount below is per level: vanilla multiplies attribute modifiers by (amplifier + 1). */
    public static final Supplier<MobEffect> SHIMMER = Services.REGISTRY.registerMobEffect("shimmer",
            () -> new ShimmerMobEffect(MobEffectCategory.BENEFICIAL, 0xB878E0)
                    .addAttributeModifier(Attributes.SCALE, ShimmerMobEffect.SCALE_ID,
                            1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.block_interaction_range"),
                            0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ENTITY_INTERACTION_RANGE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.entity_interaction_range"),
                            0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.MAX_HEALTH,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.max_health"),
                            20.0, AttributeModifier.Operation.ADD_VALUE)
                    // built-in Strength III: Strength gives +3 attack damage per level
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.attack_damage"),
                            9.0, AttributeModifier.Operation.ADD_VALUE)
                    // built-in Speed I: the same +20% movement speed as vanilla Speed (no Speed effect is given)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.movement_speed"),
                            0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    // built-in Jump Boost I: vanilla Jump Boost adds 0.1 to the jump speed and 1 block of safe
                    // fall per level (no Jump Boost effect is given)
                    .addAttributeModifier(Attributes.JUMP_STRENGTH,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.jump_strength"),
                            0.1, AttributeModifier.Operation.ADD_VALUE)
                    .addAttributeModifier(Attributes.SAFE_FALL_DISTANCE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.safe_fall_distance"),
                            1.0, AttributeModifier.Operation.ADD_VALUE));

    /** Given by shimmerbloom sneezes; regeneration, strength and growth all scale with its level. */
    public static final Supplier<MobEffect> CALM_SHIMMER = Services.REGISTRY.registerMobEffect("calm_shimmer",
            () -> new CalmShimmerMobEffect(MobEffectCategory.BENEFICIAL, 0x99B4FD)
                    // Strength gives +3 per level; three times the level -> +9 per level (scaled by level)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.calm_shimmer.attack_damage"),
                            9.0, AttributeModifier.Operation.ADD_VALUE));

    public static final Supplier<MobEffect> PHOENIX = Services.REGISTRY.registerMobEffect("phoenix", PhoenixMobEffect::new);

    public static final Supplier<MobEffect> YASHAR_MESMERIZE =
            Services.REGISTRY.registerMobEffect("yashar_mesmerize", YasharMesmerizeMobEffect::new);

    public static Holder<MobEffect> holder(Supplier<MobEffect> effect) {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get());
    }

    public static void init() {
    }
}
