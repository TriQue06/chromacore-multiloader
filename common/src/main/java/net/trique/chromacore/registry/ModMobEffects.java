package net.trique.chromacore.registry;

import net.trique.chromacore.Constants;
import net.trique.chromacore.effect.ShimmerMobEffect;
import net.trique.chromacore.platform.Services;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.function.Supplier;

public class ModMobEffects {

    public static final Supplier<MobEffect> SHIMMER = Services.REGISTRY.registerMobEffect("shimmer",
            () -> new ShimmerMobEffect(MobEffectCategory.BENEFICIAL, 0xB878E0)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID,"effect.shimmer.attack_damage"),
                            1.5, AttributeModifier.Operation.ADD_VALUE)
                    .addAttributeModifier(Attributes.ATTACK_SPEED,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID,"effect.shimmer.attack_speed"),
                            0.33, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.SCALE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID,"effect.shimmer.scale"),
                            0.33, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID,"effect.shimmer.block_interaction_range"),
                            1.5, AttributeModifier.Operation.ADD_VALUE)
                    .addAttributeModifier(Attributes.MAX_HEALTH,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID,"effect.shimmer.max_health"),
                            1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID,"effect.shimmer.movement_speed"),
                            0.33, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.JUMP_STRENGTH,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID,"effect.shimmer.jump_strength"),
                            0.33, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public static void init() {
    }
}
