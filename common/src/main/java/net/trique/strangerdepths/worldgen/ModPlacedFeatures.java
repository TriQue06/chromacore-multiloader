package net.trique.strangerdepths.worldgen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Vec3i;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.SolidPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.WouldSurvivePredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.registry.ModBlocks;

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
    /** Shimmerblooms on the ground around large purple mushrooms (the two live together). */
    public static final ResourceKey<PlacedFeature> SHIMMERBLOOM_NEAR_MUSHROOM = key("shimmerbloom_near_mushroom");
    public static final ResourceKey<PlacedFeature> SAND_BLOB = key("sand_blob");
    public static final ResourceKey<PlacedFeature> CALCITE_BLOB = key("calcite_blob");
    public static final ResourceKey<PlacedFeature> GLEAMING_VINES = key("gleaming_vines");
    public static final ResourceKey<PlacedFeature> SCORCHING_VINES = key("scorching_vines");
    public static final ResourceKey<PlacedFeature> SCORCHING_POPPY = key("scorching_poppy");
    public static final ResourceKey<PlacedFeature> SCORCHING_SHRUB = key("scorching_shrub");
    public static final ResourceKey<PlacedFeature> PHOENIXTONE_ORE = key("phoenixtone_ore");
    public static final ResourceKey<PlacedFeature> SCORCHING_STONE_BLOB = key("scorching_stone_blob");
    public static final ResourceKey<PlacedFeature> SCORCHING_DEEPSLATE_BLOB = key("scorching_deepslate_blob");
    public static final ResourceKey<PlacedFeature> CELESTINE_CLUSTER = key("celestine_cluster");
    public static final ResourceKey<PlacedFeature> LARGE_CELESTINE = key("large_celestine");
    public static final ResourceKey<PlacedFeature> YASHARIUM_ORE = key("yasharium_ore");
    public static final ResourceKey<PlacedFeature> LARGE_GRAVITIUM = key("large_gravitium");
    public static final ResourceKey<PlacedFeature> LARGE_GRAVITIUM_HANGING = key("large_gravitium_hanging");
    public static final ResourceKey<PlacedFeature> EXTRA_LARGE_GRAVITIUM = key("extra_large_gravitium");
    public static final ResourceKey<PlacedFeature> EXTRA_LARGE_GRAVITIUM_HANGING = key("extra_large_gravitium_hanging");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {

        HolderGetter<Feature> configuredFeatures = context.lookup(Registries.FEATURE);

        BlockPredicate shimmerbloomPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                new WouldSurvivePredicate(Vec3i.ZERO, ModBlocks.SHIMMERBLOOM.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false)));

        // scattered on their own only a tenth as often as before: they mostly grow around large purple mushrooms
        PlacementUtils.register(context, SHIMMERBLOOM, configuredFeatures.getOrThrow(ModConfiguredFeatures.SHIMMERBLOOM),
                CountPlacement.of(UniformInt.of(17, 22)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                OffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(shimmerbloomPredicate),
                BiomeFilter.biome());

        BlockPredicate purpleMushroomPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                new WouldSurvivePredicate(Vec3i.ZERO, ModBlocks.PURPLE_MUSHROOM.get().defaultBlockState()));

        PlacementUtils.register(context, PURPLE_MUSHROOM, configuredFeatures.getOrThrow(ModConfiguredFeatures.PURPLE_MUSHROOM),
                CountPlacement.of(UniformInt.of(168, 216)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                OffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(purpleMushroomPredicate),
                BiomeFilter.biome());

        BlockPredicate upFanPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                new WouldSurvivePredicate(Vec3i.ZERO, ModBlocks.SHIMMERBLOOM_FAN.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false)));

        PlacementUtils.register(context, SHIMMERBLOOM_FAN_UP, configuredFeatures.getOrThrow(ModConfiguredFeatures.SHIMMERBLOOM_FAN_UP),
                CountPlacement.of(UniformInt.of(3, 5)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                OffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(upFanPredicate),
                BiomeFilter.biome());

        BlockPredicate purpleMushroomTreePredicate = BlockPredicate.allOf(
                new WouldSurvivePredicate(Vec3i.ZERO, ModBlocks.PURPLE_MUSHROOM.get().defaultBlockState()),
                new SolidPredicate(new Vec3i(0, 15, 0)));

        PlacementUtils.register(context, PURPLE_MUSHROOM_TREE, configuredFeatures.getOrThrow(ModConfiguredFeatures.PURPLE_MUSHROOM_TREE),
                // 3/4 of the earlier 90-120
                CountPlacement.of(UniformInt.of(68, 90)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BlockPredicateFilter.forPredicate(purpleMushroomTreePredicate),
                BiomeFilter.biome());

        // ground shimmerblooms clustered around the foot of large purple mushroom stems
        List<BlockPredicate> nearStem = new ArrayList<>();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    nearStem.add(BlockPredicate.matchesBlocks(new Vec3i(dx, dy, dz), List.of(ModBlocks.PURPLE_MUSHROOM_STEM.get())));
                }
            }
        }
        PlacementUtils.register(context, SHIMMERBLOOM_NEAR_MUSHROOM, configuredFeatures.getOrThrow(ModConfiguredFeatures.SHIMMERBLOOM),
                CountPlacement.of(UniformInt.of(240, 300)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(4, 8)),
                OffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(shimmerbloomPredicate, BlockPredicate.anyOf(nearStem))),
                BiomeFilter.biome());

        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_NORTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_NORTH, Direction.NORTH);
        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_SOUTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_SOUTH, Direction.SOUTH);
        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_EAST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_EAST, Direction.EAST);
        registerWallFan(context, configuredFeatures, SHIMMERBLOOM_FAN_WEST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_WEST, Direction.WEST);

        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_NORTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_NORTH, Direction.NORTH);
        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_SOUTH, ModConfiguredFeatures.SHIMMERBLOOM_FAN_SOUTH, Direction.SOUTH);
        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_EAST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_EAST, Direction.EAST);
        registerStemFan(context, configuredFeatures, SHIMMERBLOOM_FAN_STEM_WEST, ModConfiguredFeatures.SHIMMERBLOOM_FAN_WEST, Direction.WEST);

        // a quarter fewer than before (6-9), each a quarter bigger (60 blocks instead of 48)
        PlacementUtils.register(context, SAND_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.SAND_BLOB),
                CountPlacement.of(UniformInt.of(4, 7)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, CALCITE_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.CALCITE_BLOB),
                CountPlacement.of(UniformInt.of(12, 18)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        PlacementUtils.register(context, GLEAMING_VINES, configuredFeatures.getOrThrow(ModConfiguredFeatures.GLEAMING_VINES),
                CountPlacement.of(10),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        // ---------------------------------------------------------------- Scorching Caves

        // 3/4 of the gleaming vines' count (10 per chunk), columns half as long (ScorchingVinesFeature.lengthScale)
        PlacementUtils.register(context, SCORCHING_VINES, configuredFeatures.getOrThrow(ModConfiguredFeatures.SCORCHING_VINES),
                CountPlacement.of(UniformInt.of(7, 8)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                BiomeFilter.biome());

        // half as frequent as the purple mushroom in the Shimmer Caves
        PlacementUtils.register(context, SCORCHING_POPPY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SCORCHING_POPPY),
                CountPlacement.of(UniformInt.of(84, 108)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                OffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.matchesTag(BlockTags.AIR),
                        new WouldSurvivePredicate(Vec3i.ZERO, ModBlocks.SCORCHING_POPPY.get().defaultBlockState()))),
                BiomeFilter.biome());

        // very common ground cover, but leaves bare patches
        PlacementUtils.register(context, SCORCHING_SHRUB, configuredFeatures.getOrThrow(ModConfiguredFeatures.SCORCHING_SHRUB),
                CountPlacement.of(UniformInt.of(280, 347)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                OffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.matchesTag(BlockTags.AIR),
                        new WouldSurvivePredicate(Vec3i.ZERO, ModBlocks.SCORCHING_SHRUB.get().defaultBlockState()))),
                BiomeFilter.biome());

        // medium frequency. Scorchstone is laid by the material rule while the terrain is built, so it is
        // already there when features run; the veins only need to be tried where the cave biome actually
        // is (underground), otherwise the biome filter throws most attempts away.
        PlacementUtils.register(context, PHOENIXTONE_ORE, configuredFeatures.getOrThrow(ModConfiguredFeatures.PHOENIXTONE_ORE),
                CountPlacement.of(24),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(64)),
                BiomeFilter.biome());

        // big stone blobs in the upper part, deepslate blobs in the deep part
        PlacementUtils.register(context, SCORCHING_STONE_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.SCORCHING_STONE_BLOB),
                CountPlacement.of(UniformInt.of(10, 14)),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-8), VerticalAnchor.top()),
                BiomeFilter.biome());

        PlacementUtils.register(context, SCORCHING_DEEPSLATE_BLOB, configuredFeatures.getOrThrow(ModConfiguredFeatures.SCORCHING_DEEPSLATE_BLOB),
                CountPlacement.of(UniformInt.of(8, 12)),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(16)),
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

        // as often as iron's main band (10 veins per chunk), from -64 to 16, densest at -24
        PlacementUtils.register(context, YASHARIUM_ORE, configuredFeatures.getOrThrow(ModConfiguredFeatures.YASHARIUM_ORE),
                CountPlacement.of(10),
                InSquarePlacement.spread(),
                HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(16)),
                BiomeFilter.biome());

        // ---------------------------------------------------------------- Gravitium Valley (End)

        // the surface ones start on the island top; the hanging ones scan down from it to the underside
        PlacementUtils.register(context, LARGE_GRAVITIUM, configuredFeatures.getOrThrow(ModConfiguredFeatures.LARGE_GRAVITIUM),
                CountPlacement.of(UniformInt.of(0, 2)),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome());

        PlacementUtils.register(context, LARGE_GRAVITIUM_HANGING, configuredFeatures.getOrThrow(ModConfiguredFeatures.LARGE_GRAVITIUM_HANGING),
                CountPlacement.of(UniformInt.of(0, 2)),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome());

        // rarer, but common enough that nearly every valley has some of each
        PlacementUtils.register(context, EXTRA_LARGE_GRAVITIUM, configuredFeatures.getOrThrow(ModConfiguredFeatures.EXTRA_LARGE_GRAVITIUM),
                RarityFilter.onAverageOnceEvery(24),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome());

        PlacementUtils.register(context, EXTRA_LARGE_GRAVITIUM_HANGING, configuredFeatures.getOrThrow(ModConfiguredFeatures.EXTRA_LARGE_GRAVITIUM_HANGING),
                RarityFilter.onAverageOnceEvery(24),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome());
    }

    private static void registerWallFan(BootstrapContext<PlacedFeature> context, HolderGetter<Feature> configuredFeatures,
            ResourceKey<PlacedFeature> placedKey, ResourceKey<Feature> configuredKey, Direction facing) {

        BlockPredicate survivalPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                new WouldSurvivePredicate(Vec3i.ZERO, 
                        ModBlocks.SHIMMERBLOOM_WALL_FAN.get().defaultBlockState()
                                .setValue(BaseCoralWallFanBlock.FACING, facing)
                                .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false)));

        PlacementModifier[] modifiers = {
                CountPlacement.of(UniformInt.of(9, 14)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(6, 10)),
                OffsetPlacement.ofTriangle(2, 1),
                BlockPredicateFilter.forPredicate(survivalPredicate),
                BiomeFilter.biome()
        };

        PlacementUtils.register(context, placedKey, configuredFeatures.getOrThrow(configuredKey), modifiers);
    }

    private static void registerStemFan(BootstrapContext<PlacedFeature> context, HolderGetter<Feature> configuredFeatures,
            ResourceKey<PlacedFeature> placedKey, ResourceKey<Feature> configuredKey, Direction facing) {

        BlockPredicate survivalPredicate = BlockPredicate.allOf(
                BlockPredicate.matchesTag(BlockTags.AIR),
                BlockPredicate.matchesBlocks(facing.getOpposite().getUnitVec3i(), List.of(ModBlocks.PURPLE_MUSHROOM_STEM.get())),
                new WouldSurvivePredicate(Vec3i.ZERO, 
                        ModBlocks.SHIMMERBLOOM_WALL_FAN.get().defaultBlockState()
                                .setValue(BaseCoralWallFanBlock.FACING, facing)
                                .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false)));

        PlacementModifier[] modifiers = {
                CountPlacement.of(UniformInt.of(200, 260)),
                InSquarePlacement.spread(),
                PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                CountPlacement.of(UniformInt.of(1, 4)),
                OffsetPlacement.ofTriangle(1, 2),
                BlockPredicateFilter.forPredicate(survivalPredicate),
                BiomeFilter.biome()
        };

        PlacementUtils.register(context, placedKey, configuredFeatures.getOrThrow(configuredKey), modifiers);
    }

    private static ResourceKey<PlacedFeature> key(String id) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }
}
