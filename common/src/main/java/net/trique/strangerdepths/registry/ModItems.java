package net.trique.strangerdepths.registry;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.item.CelestineHammerItem;
import net.trique.strangerdepths.item.CelestineShieldItem;
import net.trique.strangerdepths.item.CelestineSpikeItem;
import net.trique.strangerdepths.item.CelestineWandItem;
import net.trique.strangerdepths.item.GhostArrowItem;
import net.trique.strangerdepths.item.GhostBowItem;
import net.trique.strangerdepths.item.PhoenixWandItem;
import net.trique.strangerdepths.item.ShadowstepDaggerItem;
import net.trique.strangerdepths.item.ShimmerItem;
import net.trique.strangerdepths.item.YasharEyeItem;
import net.trique.strangerdepths.platform.Services;

public class ModItems {

    /** Casts, hits, shots or blocks before the gear breaks. */
    private static final int WAND_DURABILITY = 120;
    private static final int GEAR_DURABILITY = 240;

    // the materials come first: the gear further down is repaired with them
    public static final Supplier<Item> CELESTINE_SHARD = registerItem("celestine_shard", Item::new);
    public static final Supplier<Item> GRAVITIUM = registerItem("gravitium", Item::new, properties -> properties.rarity(Rarity.UNCOMMON));
    public static final Supplier<Item> PHOENIXTONE = registerItem("phoenixtone", Item::new, properties -> properties.rarity(Rarity.UNCOMMON));
    public static final Supplier<Item> YASHARIUM = registerItem("yasharium", Item::new, properties -> properties.rarity(Rarity.UNCOMMON));

    public static final Supplier<Item> LEPIDOLITE = registerBlock("lepidolite", ModBlocks.LEPIDOLITE);
    public static final Supplier<Item> POLISHED_LEPIDOLITE = registerBlock("polished_lepidolite", ModBlocks.POLISHED_LEPIDOLITE);
    public static final Supplier<Item> CHISELED_LEPIDOLITE = registerBlock("chiseled_lepidolite", ModBlocks.CHISELED_LEPIDOLITE);
    public static final Supplier<Item> LEPIDOLITE_BRICKS = registerBlock("lepidolite_bricks", ModBlocks.LEPIDOLITE_BRICKS);

    public static final Supplier<Item> LEPIDOLITE_STAIRS = registerBlock("lepidolite_stairs", ModBlocks.LEPIDOLITE_STAIRS);
    public static final Supplier<Item> LEPIDOLITE_SLAB = registerBlock("lepidolite_slab", ModBlocks.LEPIDOLITE_SLAB);
    public static final Supplier<Item> LEPIDOLITE_WALL = registerBlock("lepidolite_wall", ModBlocks.LEPIDOLITE_WALL);

    public static final Supplier<Item> POLISHED_LEPIDOLITE_STAIRS = registerBlock("polished_lepidolite_stairs", ModBlocks.POLISHED_LEPIDOLITE_STAIRS);
    public static final Supplier<Item> POLISHED_LEPIDOLITE_SLAB = registerBlock("polished_lepidolite_slab", ModBlocks.POLISHED_LEPIDOLITE_SLAB);
    public static final Supplier<Item> POLISHED_LEPIDOLITE_WALL = registerBlock("polished_lepidolite_wall", ModBlocks.POLISHED_LEPIDOLITE_WALL);

    public static final Supplier<Item> LEPIDOLITE_BRICK_STAIRS = registerBlock("lepidolite_brick_stairs", ModBlocks.LEPIDOLITE_BRICK_STAIRS);
    public static final Supplier<Item> LEPIDOLITE_BRICK_SLAB = registerBlock("lepidolite_brick_slab", ModBlocks.LEPIDOLITE_BRICK_SLAB);
    public static final Supplier<Item> LEPIDOLITE_BRICK_WALL = registerBlock("lepidolite_brick_wall", ModBlocks.LEPIDOLITE_BRICK_WALL);

    public static final Supplier<Item> SHIMMERBLOOM = registerBlock("shimmerbloom", ModBlocks.SHIMMERBLOOM);
    public static final Supplier<Item> PURPLE_MUSHROOM = registerBlock("purple_mushroom", ModBlocks.PURPLE_MUSHROOM);
    public static final Supplier<Item> PURPLE_MUSHROOM_BLOCK = registerBlock("purple_mushroom_block", ModBlocks.PURPLE_MUSHROOM_BLOCK);
    public static final Supplier<Item> PURPLE_MUSHROOM_STEM = registerBlock("purple_mushroom_stem", ModBlocks.PURPLE_MUSHROOM_STEM);
    public static final Supplier<Item> SHIMMERLIGHT = registerBlock("shimmerlight", ModBlocks.SHIMMERLIGHT);
    public static final Supplier<Item> GLEAMING_VINES = registerBlock("gleaming_vines", ModBlocks.GLEAMING_VINES);

    public static final Supplier<Item> SCORCHSTONE = registerBlock("scorchstone", ModBlocks.SCORCHSTONE);
    public static final Supplier<Item> SCORCHSTONE_STAIRS = registerBlock("scorchstone_stairs", ModBlocks.SCORCHSTONE_STAIRS);
    public static final Supplier<Item> SCORCHSTONE_SLAB = registerBlock("scorchstone_slab", ModBlocks.SCORCHSTONE_SLAB);
    public static final Supplier<Item> SCORCHSTONE_WALL = registerBlock("scorchstone_wall", ModBlocks.SCORCHSTONE_WALL);
    public static final Supplier<Item> PHOENIXTONE_ORE = registerBlock("phoenixtone_ore", ModBlocks.PHOENIXTONE_ORE);
    public static final Supplier<Item> SCORCHING_VINES = registerBlock("scorching_vines", ModBlocks.SCORCHING_VINES);
    public static final Supplier<Item> SCORCHING_POPPY = registerBlock("scorching_poppy", ModBlocks.SCORCHING_POPPY);
    public static final Supplier<Item> SCORCHING_SHRUB = registerBlock("scorching_shrub", ModBlocks.SCORCHING_SHRUB);

    public static final Supplier<Item> CELESTINE_BLOCK = registerBlock("celestine_block", ModBlocks.CELESTINE_BLOCK);
    public static final Supplier<Item> CELESTINE_SPIKE = registerItem("celestine_spike",
            properties -> new CelestineSpikeItem(ModBlocks.CELESTINE_SPIKE.get(), ModBlocks.WALL_CELESTINE_SPIKE.get(), properties),
            Item.Properties::useBlockDescriptionPrefix);
    public static final Supplier<Item> CELESTINE_HAMMER = registerItem("celestine_hammer", CelestineHammerItem::new, properties -> properties
            .durability(GEAR_DURABILITY).enchantable(10).repairable(CELESTINE_SHARD.get()).rarity(Rarity.EPIC));
    public static final Supplier<Item> CELESTINE_SHIELD = registerItem("celestine_shield", CelestineShieldItem::new, properties -> properties
            .durability(GEAR_DURABILITY)
            .repairable(CELESTINE_SHARD.get())
            .rarity(Rarity.EPIC)
            .equippableUnswappable(EquipmentSlot.OFFHAND)
            .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
                    0.25F,
                    1.0F,
                    List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                    new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                    Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                    Optional.of(SoundEvents.SHIELD_BLOCK),
                    Optional.of(SoundEvents.SHIELD_BREAK)))
            .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK));
    public static final Supplier<Item> CELESTINE_WAND = registerItem("celestine_wand", CelestineWandItem::new, properties -> properties
            .durability(WAND_DURABILITY).enchantable(10).repairable(CELESTINE_SHARD.get()).rarity(Rarity.EPIC));

    public static final Supplier<Item> SHIMMERBLOOM_FAN = registerItem("shimmerbloom_fan",
            properties -> new StandingAndWallBlockItem(ModBlocks.SHIMMERBLOOM_FAN.get(), ModBlocks.SHIMMERBLOOM_WALL_FAN.get(), Direction.DOWN, properties),
            Item.Properties::useBlockDescriptionPrefix);

    public static final Supplier<Item> YASHAR_VISOR = registerItem("yashar_visor", Services.REGISTRY::createYasharVisor, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final Supplier<Item> SHIMMER_CAPSULE = registerItem("shimmer_capsule", Services.REGISTRY::createShimmerCapsule, properties -> properties.stacksTo(1));

    public static final Supplier<Item> SHIMMER_DUST = registerItem("shimmer_dust", Item::new);

    public static final Supplier<Item> SHIMMER = registerItem("shimmer", ShimmerItem::new, properties -> properties
            .craftRemainder(Items.GLASS_BOTTLE)
            // no food component: vanilla would add its own burp on top of the deep gulp
            .component(DataComponents.CONSUMABLE, Consumable.builder()
                    .consumeSeconds(1.6f)
                    .animation(ItemUseAnimation.DRINK)
                    .sound(SoundEvents.GENERIC_DRINK)
                    .hasConsumeParticles(false)
                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(
                            BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModMobEffects.SHIMMER.get()), ShimmerItem.DRINK_EFFECT_DURATION, 0)))
                    // the bottle is crushed in the fist (no empty bottle back), and a deep, heavy gulp
                    .onConsume(new PlaySoundConsumeEffect(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.GLASS_BREAK)))
                    .onConsume(new PlaySoundConsumeEffect(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.SHIMMER_GULP.get())))
                    .build())
            .stacksTo(16));

    public static final Supplier<Item> GRAVITIUM_BLOCK = registerBlock("gravitium_block", ModBlocks.GRAVITIUM_BLOCK);
    public static final Supplier<Item> PHOENIXTONE_BLOCK = registerBlock("phoenixtone_block", ModBlocks.PHOENIXTONE_BLOCK);
    public static final Supplier<Item> YASHARIUM_BLOCK = registerBlock("yasharium_block", ModBlocks.YASHARIUM_BLOCK);
    public static final Supplier<Item> GRAVITIUM_CLUSTER = registerBlock("gravitium_cluster", ModBlocks.GRAVITIUM_CLUSTER);
    public static final Supplier<Item> YASHARIUM_LICHEN = registerBlock("yasharium_lichen", ModBlocks.YASHARIUM_LICHEN);
    public static final Supplier<Item> YASHARIUM_ORE = registerBlock("yasharium_ore", ModBlocks.YASHARIUM_ORE);
    public static final Supplier<Item> YASHARITE = registerBlock("yasharite", ModBlocks.YASHARITE);
    public static final Supplier<Item> POLISHED_YASHARITE = registerBlock("polished_yasharite", ModBlocks.POLISHED_YASHARITE);
    public static final Supplier<Item> YASHARITE_BRICKS = registerBlock("yasharite_bricks", ModBlocks.YASHARITE_BRICKS);
    public static final Supplier<Item> YASHARITE_STAIRS = registerBlock("yasharite_stairs", ModBlocks.YASHARITE_STAIRS);
    public static final Supplier<Item> YASHARITE_SLAB = registerBlock("yasharite_slab", ModBlocks.YASHARITE_SLAB);
    public static final Supplier<Item> YASHARITE_WALL = registerBlock("yasharite_wall", ModBlocks.YASHARITE_WALL);
    public static final Supplier<Item> POLISHED_YASHARITE_STAIRS = registerBlock("polished_yasharite_stairs", ModBlocks.POLISHED_YASHARITE_STAIRS);
    public static final Supplier<Item> POLISHED_YASHARITE_SLAB = registerBlock("polished_yasharite_slab", ModBlocks.POLISHED_YASHARITE_SLAB);
    public static final Supplier<Item> POLISHED_YASHARITE_WALL = registerBlock("polished_yasharite_wall", ModBlocks.POLISHED_YASHARITE_WALL);
    public static final Supplier<Item> YASHARITE_BRICK_STAIRS = registerBlock("yasharite_brick_stairs", ModBlocks.YASHARITE_BRICK_STAIRS);
    public static final Supplier<Item> YASHARITE_BRICK_SLAB = registerBlock("yasharite_brick_slab", ModBlocks.YASHARITE_BRICK_SLAB);
    public static final Supplier<Item> YASHARITE_BRICK_WALL = registerBlock("yasharite_brick_wall", ModBlocks.YASHARITE_BRICK_WALL);

    public static final Supplier<Item> SHADOWSTEP_DAGGER = registerItem("shadowstep_dagger", ShadowstepDaggerItem::new, properties -> properties
            // sword() sets the durability and repair item of diamond, so ours come after it
            .sword(ToolMaterial.DIAMOND, 2.0F, -2.0F).durability(GEAR_DURABILITY).repairable(GRAVITIUM.get()).rarity(Rarity.EPIC));
    public static final Supplier<Item> PHOENIX_WAND = registerItem("phoenix_wand", PhoenixWandItem::new, properties -> properties
            .durability(WAND_DURABILITY).enchantable(10).repairable(PHOENIXTONE.get()).rarity(Rarity.EPIC));
    public static final Supplier<Item> GHOST_BOW = registerItem("ghost_bow", GhostBowItem::new, properties -> properties
            .durability(GEAR_DURABILITY).enchantable(1).repairable(GRAVITIUM.get()).rarity(Rarity.EPIC));

    public static final Supplier<Item> GHOST_ARROW = registerItem("ghost_arrow", GhostArrowItem::new);

    public static final Supplier<Item> YASHAR_EYE = registerItem("yashar_eye", YasharEyeItem::new,
            properties -> properties.stacksTo(16).rarity(Rarity.UNCOMMON));
    public static final Supplier<Item> YASHAR_EYE_SPAWN_EGG = registerItem("yashar_eye_spawn_egg", SpawnEggItem::new,
            properties -> properties.spawnEgg(ModEntities.YASHAR_EYE.get()));

    private static Supplier<Item> registerBlock(String id, Supplier<Block> block) {
        return registerItem(id, properties -> new BlockItem(block.get(), properties), Item.Properties::useBlockDescriptionPrefix);
    }

    private static Supplier<Item> registerItem(String id, Function<Item.Properties, Item> factory) {
        return registerItem(id, factory, properties -> properties);
    }

    private static Supplier<Item> registerItem(String id, Function<Item.Properties, Item> factory, UnaryOperator<Item.Properties> properties) {
        return Services.REGISTRY.registerItem(id, () -> factory.apply(properties.apply(new Item.Properties().setId(key(id)))));
    }

    private static ResourceKey<Item> key(String id) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }

    public static void init() {
    }
}
