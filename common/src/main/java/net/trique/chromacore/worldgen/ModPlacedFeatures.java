package net.trique.chromacore.worldgen;

import net.trique.chromacore.Constants;
import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;

public class ModPlacedFeatures {

    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM = key("shimmerbloom");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_NORTH = key("shimmerbloom_fan_north");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_SOUTH = key("shimmerbloom_fan_south");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_EAST = key("shimmerbloom_fan_east");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_WEST = key("shimmerbloom_fan_west");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_STEM_NORTH = key("shimmerbloom_fan_stem_north");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_STEM_SOUTH = key("shimmerbloom_fan_stem_south");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_STEM_EAST = key("shimmerbloom_fan_stem_east");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_STEM_WEST = key("shimmerbloom_fan_stem_west");
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_FAN_UP = key("shimmerbloom_fan_up");
    public static final ResourceKey<PlacedFeature> PURPLE_MUSHROOM = key("purple_mushroom");
    public static final ResourceKey<PlacedFeature> PURPLE_MUSHROOM_TREE = key("purple_mushroom_tree");
    public static final ResourceKey<PlacedFeature> SULFUR_BLOB = key("sulfur_blob");
    public static final ResourceKey<PlacedFeature> SAND_BLOB = key("sand_blob");
    public static final ResourceKey<PlacedFeature> CALCITE_BLOB = key("calcite_blob");
    public static final ResourceKey<PlacedFeature> SHIMMERING_VINES = key("shimmering_vines");
    public static final ResourceKey<PlacedFeature> CELESTINE_CLUSTER = key("celestine_cluster");
    public static final ResourceKey<PlacedFeature> LARGE_CELESTINE = key("large_celestine");
    public static final ResourceKey<PlacedFeature> TERRACOTTA_BLOB = key("terracotta_blob");
    public static final ResourceKey<PlacedFeature> YELLOW_TERRACOTTA_BLOB = key("yellow_terracotta_blob");
    public static final ResourceKey<PlacedFeature> ORANGE_TERRACOTTA_BLOB = key("orange_terracotta_blob");
    public static final ResourceKey<PlacedFeature> RED_TERRACOTTA_BLOB = key("red_terracotta_blob");
    public static final ResourceKey<PlacedFeature> LARGE_AMBER = key("large_amber");
    public static final ResourceKey<PlacedFeature> AMBER_BLOB = key("amber_blob");
    public static final ResourceKey<PlacedFeature> AMBER_DEPOSIT_BLOB = key("amber_deposit_blob");
    public static final ResourceKey<PlacedFeature> AMBER_CLUSTER = key("amber_cluster");
    public static final ResourceKey<PlacedFeature> RESIN_LAYER_BLOB = key("resin_layer_blob");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {

        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        BlockPredicate shimmerbloomPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                BlockPredicate.wouldSurvive(ModBlocks.SHIMMERBLOOM.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false), BlockPos.ZERO));

        PlacementUtils.register(context, SHIMMERBLOOM, configuredFeatures.getOrThrow(ModConfiguredFeatures.SHIMMERBLOOM),
                CountPlacement.of(UniformInt.of(84, 108)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                RandomOffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(shimmerbloomPredicate),
                BiomeFilter.biome());

        BlockPredicate purpleMushroomPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                BlockPredicate.wouldSurvive(ModBlocks.PURPLE_MUSHROOM.get().defaultBlockState(), BlockPos.ZERO));

        PlacementUtils.register(context, PURPLE_MUSHROOM, configuredFeatures.getOrThrow(ModConfiguredFeatures.PURPLE_MUSHROOM),
                CountPlacement.of(UniformInt.of(168, 216)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                RandomOffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(purpleMushroomPredicate),
                BiomeFilter.biome());

        BlockPredicate upFanPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                BlockPredicate.wouldSurvive(ModBlocks.SHIMMERBLOOM_FAN.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false), BlockPos.ZERO));

        PlacementUtils.register(context, SHIMMERBLOOM_FAN_UP, configuredFeatures.getOrThrow(ModConfiguredFeatures.SHIMMERBLOOM_FAN_UP),
                CountPlacement.of(UniformInt.of(30, 48)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                RandomOffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(upFanPredicate),
                BiomeFilter.biome());

        BlockPredicate purpleMushroomTreePredicate = BlockPredicate.allOf(
                BlockPredicate.wouldSurvive(ModBlocks.PURPLE_MUSHROOM.get().defaultBlockState(), BlockPos.ZERO),
                BlockPredicate.solid(new BlockPos(0, 15, 0)));

        PlacementUtils.register(context, PURPLE_MUSHROOM_TREE, configuredFeatures.getOrThrow(ModConfiguredFeatures.PURPLE_MUSHROOM_TREE),
                CountPlacement.of(UniformInt.of(90, 120)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BlockPredicateFilter.forPredicate(purpleMushroomTreePredicate),
                BiomeFilter.biome());

        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_NORTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_NORTH, Direction.NORTH);
        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_SOUTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_SOUTH, Direction.SOUTH);
        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_EAST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_EAST, Direction.EAST);
        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_WEST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_WEST, Direction.WEST);

        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_NORTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_NORTH, Direction.NORTH);
        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_SOUTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_SOUTH, Direction.SOUTH);
        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_EAST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_EAST, Direction.EAST);
        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_WEST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_WEST, Direction.WEST);

        PlacementUtils.register(context, SULFUR_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.SULFUR_BLOB),
                CountPlacement.of(UniformInt.of(12, 18)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, SAND_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.SAND_BLOB),
                CountPlacement.of(UniformInt.of(6, 9)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, CALCITE_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.CALCITE_BLOB),
                CountPlacement.of(UniformInt.of(12, 18)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, SHIMMERING_VINES, configuredFeatures.getOrThrow(ModConfiguredFeatures.SHIMMERING_VINES),
                CountPlacement.of(10),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, CELESTINE_CLUSTER, configuredFeatures.getOrThrow(ModConfiguredFeatures.CELESTINE_CLUSTER),
                CountPlacement.of(UniformInt.of(48, 96)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, LARGE_CELESTINE, configuredFeatures.getOrThrow(ModConfiguredFeatures.LARGE_CELESTINE),
                CountPlacement.of(UniformInt.of(10, 48)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, TERRACOTTA_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.TERRACOTTA_BLOB),
                CountPlacement.of(UniformInt.of(32, 48)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, YELLOW_TERRACOTTA_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.YELLOW_TERRACOTTA_BLOB),
                CountPlacement.of(UniformInt.of(32, 48)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, ORANGE_TERRACOTTA_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.ORANGE_TERRACOTTA_BLOB),
                CountPlacement.of(UniformInt.of(32, 48)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, RED_TERRACOTTA_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.RED_TERRACOTTA_BLOB),
                CountPlacement.of(UniformInt.of(32, 48)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, AMBER_DEPOSIT_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.AMBER_DEPOSIT_BLOB),
                CountPlacement.of(UniformInt.of(7, 10)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, LARGE_AMBER, configuredFeatures.getOrThrow(ModConfiguredFeatures.LARGE_AMBER),
                CountPlacement.of(UniformInt.of(10, 48)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, AMBER_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.AMBER_BLOB),
                CountPlacement.of(UniformInt.of(12, 18)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        BlockPredicate amberClusterPredicate = BlockPredicate.matchesTag(BlockTags.AIR);

        PlacementUtils.register(context, AMBER_CLUSTER, configuredFeatures.getOrThrow(ModConfiguredFeatures.AMBER_CLUSTER),
                CountPlacement.of(UniformInt.of(80, 128)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(3, 6)),
                RandomOffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(amberClusterPredicate),
                BiomeFilter.biome());

        PlacementUtils.register(context, RESIN_LAYER_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.RESIN_LAYER_BLOB),
                CountPlacement.of(UniformInt.of(40, 64)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());
    }

    private static void registerWallFan(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures,
            ResourceKey<PlacedFeature> placedKey, ResourceKey<ConfiguredFeature<?, ?>> configuredKey, Direction facing) {

        BlockPredicate survivalPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                BlockPredicate.wouldSurvive(
                        ModBlocks.SHIMMERBLOOM_WALL_FAN.get().defaultBlockState()
                                .setValue(BaseCoralWallFanBlock.FACING, facing)
                                .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false),
                        BlockPos.ZERO));

        PlacementModifier[] modifiers = {
                CountPlacement.of(UniformInt.of(90, 144)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                RandomOffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(survivalPredicate),
                BiomeFilter.biome()
        };

        PlacementUtils.register(context, placedKey, configuredFeatures.getOrThrow(configuredKey), modifiers);
    }

    private static void registerStemFan(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures,
            ResourceKey<PlacedFeature> placedKey, ResourceKey<ConfiguredFeature<?, ?>> configuredKey, Direction facing) {

        BlockPredicate survivalPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                BlockPredicate.matchesBlocks(facing.getOpposite().getUnitVec3i(), ModBlocks.PURPLE_MUSHROOM_STEM.get()),
                BlockPredicate.wouldSurvive(
                        ModBlocks.SHIMMERBLOOM_WALL_FAN.get().defaultBlockState()
                                .setValue(BaseCoralWallFanBlock.FACING, facing)
                                .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false),
                        BlockPos.ZERO));

        PlacementModifier[] modifiers = {
                CountPlacement.of(UniformInt.of(200, 260)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(1, 4)),
                RandomOffsetPlacement.ofTriangle(1, 2),
                BlockPredicateFilter.forPredicate(survivalPredicate),
                BiomeFilter.biome()
        };

        PlacementUtils.register(context, placedKey, configuredFeatures.getOrThrow(configuredKey), modifiers);
    }

    private static ResourceKey<PlacedFeature> key(String id) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }
}
