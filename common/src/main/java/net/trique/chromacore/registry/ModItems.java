package net.trique.chromacore.registry;

import net.trique.chromacore.item.CelestineHammerItem;
import net.trique.chromacore.item.CelestineWandItem;
import net.trique.chromacore.item.PhoenixWandItem;
import net.trique.chromacore.item.YashariumWandItem;
import net.trique.chromacore.Constants;
import net.trique.chromacore.item.CelestineShardItem;
import net.trique.chromacore.item.CelestineSpikeItem;
import net.trique.chromacore.item.ConceptWeaponItem;
import net.trique.chromacore.item.CelestineShieldItem;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.BlocksAttacks;
import java.util.List;
import java.util.Optional;
import net.trique.chromacore.item.ShimmerItem;
import net.trique.chromacore.item.GravitiumAsArrowItem;
import net.trique.chromacore.item.gear.GhostBowItem;
import net.trique.chromacore.item.gear.ShadowstepDaggerItem;
import net.trique.chromacore.platform.Services;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public class ModItems {

    public static final Supplier<Item> LEPIDOLITE = register("lepidolite", ModBlocks.LEPIDOLITE);
    public static final Supplier<Item> POLISHED_LEPIDOLITE = register("polished_lepidolite", ModBlocks.POLISHED_LEPIDOLITE);
    public static final Supplier<Item> CHISELED_LEPIDOLITE = register("chiseled_lepidolite", ModBlocks.CHISELED_LEPIDOLITE);
    public static final Supplier<Item> LEPIDOLITE_BRICKS = register("lepidolite_bricks", ModBlocks.LEPIDOLITE_BRICKS);

    public static final Supplier<Item> LEPIDOLITE_STAIRS = register("lepidolite_stairs", ModBlocks.LEPIDOLITE_STAIRS);
    public static final Supplier<Item> LEPIDOLITE_SLAB = register("lepidolite_slab", ModBlocks.LEPIDOLITE_SLAB);
    public static final Supplier<Item> LEPIDOLITE_WALL = register("lepidolite_wall", ModBlocks.LEPIDOLITE_WALL);

    public static final Supplier<Item> POLISHED_LEPIDOLITE_STAIRS = register("polished_lepidolite_stairs", ModBlocks.POLISHED_LEPIDOLITE_STAIRS);
    public static final Supplier<Item> POLISHED_LEPIDOLITE_SLAB = register("polished_lepidolite_slab", ModBlocks.POLISHED_LEPIDOLITE_SLAB);
    public static final Supplier<Item> POLISHED_LEPIDOLITE_WALL = register("polished_lepidolite_wall", ModBlocks.POLISHED_LEPIDOLITE_WALL);

    public static final Supplier<Item> LEPIDOLITE_BRICK_STAIRS = register("lepidolite_brick_stairs", ModBlocks.LEPIDOLITE_BRICK_STAIRS);
    public static final Supplier<Item> LEPIDOLITE_BRICK_SLAB = register("lepidolite_brick_slab", ModBlocks.LEPIDOLITE_BRICK_SLAB);
    public static final Supplier<Item> LEPIDOLITE_BRICK_WALL = register("lepidolite_brick_wall", ModBlocks.LEPIDOLITE_BRICK_WALL);

    public static final Supplier<Item> SHIMMERBLOOM = register("shimmerbloom", ModBlocks.SHIMMERBLOOM);
    public static final Supplier<Item> PURPLE_MUSHROOM = register("purple_mushroom", ModBlocks.PURPLE_MUSHROOM);
    public static final Supplier<Item> PURPLE_MUSHROOM_BLOCK = register("purple_mushroom_block", ModBlocks.PURPLE_MUSHROOM_BLOCK);
    public static final Supplier<Item> PURPLE_MUSHROOM_STEM = register("purple_mushroom_stem", ModBlocks.PURPLE_MUSHROOM_STEM);
    public static final Supplier<Item> SHIMMERLIGHT = register("shimmerlight", ModBlocks.SHIMMERLIGHT);
    public static final Supplier<Item> GLEAMING_VINES = register("gleaming_vines", ModBlocks.GLEAMING_VINES);
    public static final Supplier<Item> PHOENIXTONE_ORE = register("phoenixtone_ore", ModBlocks.PHOENIXTONE_ORE);
    public static final Supplier<Item> SCORCHING_VINES = register("scorching_vines", ModBlocks.SCORCHING_VINES);
    public static final Supplier<Item> SCORCHING_POPPY = register("scorching_poppy", ModBlocks.SCORCHING_POPPY);
    public static final Supplier<Item> SCORCHING_SHRUB = register("scorching_shrub", ModBlocks.SCORCHING_SHRUB);

    public static final Supplier<Item> CELESTINE_BLOCK = register("celestine_block", ModBlocks.CELESTINE_BLOCK);
    public static final Supplier<Item> CELESTINE_SPIKE = Services.REGISTRY.registerItem("celestine_spike", () -> new CelestineSpikeItem(
            ModBlocks.CELESTINE_SPIKE.get(), ModBlocks.WALL_CELESTINE_SPIKE.get(),
            new Item.Properties().setId(key("celestine_spike")).useBlockDescriptionPrefix()));
    public static final Supplier<Item> CELESTINE_SHARD = Services.REGISTRY.registerItem("celestine_shard", () -> new CelestineShardItem(new Item.Properties().setId(key("celestine_shard"))));
    public static final Supplier<Item> SCORCHSTONE = register("scorchstone", ModBlocks.SCORCHSTONE);
    public static final Supplier<Item> CELESTINE_HAMMER = Services.REGISTRY.registerItem("celestine_hammer", () -> new CelestineHammerItem(new Item.Properties().setId(key("celestine_hammer")).stacksTo(1).rarity(Rarity.EPIC)));
    /** Working name: the Celestine Hammer's golden counterpart. */
    public static final Supplier<Item> CONCEPT_WEAPON = Services.REGISTRY.registerItem("concept_weapon", () -> new ConceptWeaponItem(new Item.Properties().setId(key("concept_weapon")).stacksTo(1).rarity(Rarity.EPIC)));
    public static final Supplier<Item> CELESTINE_SHIELD = Services.REGISTRY.registerItem("celestine_shield", () -> new CelestineShieldItem(new Item.Properties()
            .setId(key("celestine_shield"))
            .durability(672)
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
            .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)));
    public static final Supplier<Item> CELESTINE_WAND = Services.REGISTRY.registerItem("celestine_wand", () -> new CelestineWandItem(new Item.Properties().setId(key("celestine_wand")).stacksTo(1).rarity(Rarity.EPIC)));


    public static final Supplier<Item> SHIMMERBLOOM_FAN = Services.REGISTRY.registerItem("shimmerbloom_fan", () -> new StandingAndWallBlockItem(
            ModBlocks.SHIMMERBLOOM_FAN.get(),
            ModBlocks.SHIMMERBLOOM_WALL_FAN.get(),
            Direction.DOWN,
            new Item.Properties().setId(key("shimmerbloom_fan")).useBlockDescriptionPrefix()));

    public static final Supplier<Item> YASHAR_VISOR = Services.REGISTRY.registerItem("yashar_visor", () -> Services.REGISTRY.createYasharVisor(new Item.Properties().setId(key("yashar_visor")).stacksTo(1).rarity(Rarity.EPIC)));
    public static final Supplier<Item> SHIMMER_CAPSULE = Services.REGISTRY.registerItem("shimmer_capsule", () -> Services.REGISTRY.createShimmerCapsule(new Item.Properties().setId(key("shimmer_capsule")).stacksTo(1)));

    public static final Supplier<Item> SHIMMER_DUST = Services.REGISTRY.registerItem("shimmer_dust", () -> new Item(new Item.Properties().setId(key("shimmer_dust"))));

    public static final Supplier<Item> SHIMMER = Services.REGISTRY.registerItem("shimmer", () -> new ShimmerItem(new Item.Properties()
            .setId(key("shimmer"))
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
            .stacksTo(16)));

    public static final Supplier<Item> GRAVITIUM_BLOCK = register("gravitium_block", ModBlocks.GRAVITIUM_BLOCK);
    public static final Supplier<Item> PHOENIXTONE_BLOCK = register("phoenixtone_block", ModBlocks.PHOENIXTONE_BLOCK);
    public static final Supplier<Item> YASHARIUM_BLOCK = register("yasharium_block", ModBlocks.YASHARIUM_BLOCK);
    public static final Supplier<Item> GRAVITIUM_CLUSTER = register("gravitium_cluster", ModBlocks.GRAVITIUM_CLUSTER);
    public static final Supplier<Item> YASHARIUM_LICHEN = register("yasharium_lichen", ModBlocks.YASHARIUM_LICHEN);
    public static final Supplier<Item> YASHARIUM_ORE = register("yasharium_ore", ModBlocks.YASHARIUM_ORE);
    public static final Supplier<Item> YASHARITE = register("yasharite", ModBlocks.YASHARITE);

    public static final Supplier<Item> SHADOWSTEP_DAGGER = Services.REGISTRY.registerItem("shadowstep_dagger", () -> new ShadowstepDaggerItem(new Item.Properties().setId(key("shadowstep_dagger")).rarity(Rarity.EPIC).durability(240)));
    public static final Supplier<Item> PHOENIX_WAND = Services.REGISTRY.registerItem("phoenix_wand", () -> new PhoenixWandItem(new Item.Properties().setId(key("phoenix_wand")).stacksTo(1).durability(250).rarity(Rarity.EPIC)));
    public static final Supplier<Item> GHOST_BOW = Services.REGISTRY.registerItem("ghost_bow", () -> new GhostBowItem(new Item.Properties().setId(key("ghost_bow")).stacksTo(1).rarity(Rarity.EPIC).durability(240)));

    public static final Supplier<Item> GRAVITIUM = Services.REGISTRY.registerItem("gravitium", () -> new GravitiumAsArrowItem(new Item.Properties().setId(key("gravitium")).rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> PHOENIXTONE = Services.REGISTRY.registerItem("phoenixtone", () -> new Item(new Item.Properties().setId(key("phoenixtone")).rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> YASHARIUM = Services.REGISTRY.registerItem("yasharium", () -> new Item(new Item.Properties().setId(key("yasharium")).rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> YASHARIUM_WAND = Services.REGISTRY.registerItem("yasharium_wand", () -> new YashariumWandItem(new Item.Properties().setId(key("yasharium_wand")).stacksTo(1).rarity(Rarity.EPIC)));


    private static Supplier<Item> register(String id, Supplier<Block> block) {
        return Services.REGISTRY.registerItem(id, () -> new BlockItem(block.get(), new Item.Properties().setId(key(id)).useBlockDescriptionPrefix()));
    }

    private static ResourceKey<Item> key(String id) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }

    public static void init() {
    }
}
