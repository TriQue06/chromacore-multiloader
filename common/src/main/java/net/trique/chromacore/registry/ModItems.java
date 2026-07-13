package net.trique.chromacore.registry;

import net.trique.chromacore.Constants;
import net.trique.chromacore.item.AmberShardItem;
import net.trique.chromacore.item.CelestineShardItem;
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
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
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
    public static final Supplier<Item> SHIMMERING_VINES = register("shimmering_vines", ModBlocks.SHIMMERING_VINES);

    public static final Supplier<Item> CELESTINE_BLOCK = register("celestine_block", ModBlocks.CELESTINE_BLOCK);
    public static final Supplier<Item> CELESTINE_SPIKE = register("celestine_spike", ModBlocks.CELESTINE_SPIKE);
    public static final Supplier<Item> CELESTINE_SHARD = Services.REGISTRY.registerItem("celestine_shard", () -> new CelestineShardItem(new Item.Properties().setId(key("celestine_shard"))));

    public static final Supplier<Item> AMBER_BLOCK = register("amber_block", ModBlocks.AMBER_BLOCK);
    public static final Supplier<Item> AMBER_CLUSTER = register("amber_cluster", ModBlocks.AMBER_CLUSTER);
    public static final Supplier<Item> AMBER_SHARD = Services.REGISTRY.registerItem("amber_shard", () -> new AmberShardItem(new Item.Properties().setId(key("amber_shard"))));

    public static final Supplier<Item> SHIMMERBLOOM_FAN = Services.REGISTRY.registerItem("shimmerbloom_fan", () -> new StandingAndWallBlockItem(
            ModBlocks.SHIMMERBLOOM_FAN.get(),
            ModBlocks.SHIMMERBLOOM_WALL_FAN.get(),
            Direction.DOWN,
            new Item.Properties().setId(key("shimmerbloom_fan")).useBlockDescriptionPrefix()));

    public static final Supplier<Item> SHIMMER_DUST = Services.REGISTRY.registerItem("shimmer_dust", () -> new Item(new Item.Properties().setId(key("shimmer_dust"))));

    public static final Supplier<Item> SHIMMER = Services.REGISTRY.registerItem("shimmer", () -> new Item(new Item.Properties()
            .setId(key("shimmer"))
            .craftRemainder(Items.GLASS_BOTTLE)
            .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.1f).alwaysEdible().build(),
                    Consumable.builder()
                            .consumeSeconds(1.6f)
                            .animation(ItemUseAnimation.DRINK)
                            .sound(SoundEvents.GENERIC_DRINK)
                            .hasConsumeParticles(false)
                            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(
                                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModMobEffects.SHIMMER.get()), 90 * 20, 0)))
                            .onConsume(new PlaySoundConsumeEffect(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME)))
                            .onConsume(new PlaySoundConsumeEffect(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ENCHANTMENT_TABLE_USE)))
                            .build())
            .usingConvertsTo(Items.GLASS_BOTTLE)
            .stacksTo(16)));

    private static Supplier<Item> register(String id, Supplier<Block> block) {
        return Services.REGISTRY.registerItem(id, () -> new BlockItem(block.get(), new Item.Properties().setId(key(id)).useBlockDescriptionPrefix()));
    }

    private static ResourceKey<Item> key(String id) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }

    public static void init() {
    }
}
