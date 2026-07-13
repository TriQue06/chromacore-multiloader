package net.trique.chromacore.worldgen;

import net.trique.chromacore.Constants;
import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModFeatures;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ClampedInt;
import net.minecraft.util.valueproviders.ClampedNormalFloat;
import net.minecraft.util.valueproviders.UniformFloat;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.HugeFungusConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SpeleothemClusterConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class ModConfiguredFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> SHIMMERBLOOM = key("shimmerbloom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHIMMERBLOOM_FAN_NORTH = key("shimmerbloom_fan_north");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHIMMERBLOOM_FAN_SOUTH = key("shimmerbloom_fan_south");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHIMMERBLOOM_FAN_EAST = key("shimmerbloom_fan_east");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHIMMERBLOOM_FAN_WEST = key("shimmerbloom_fan_west");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHIMMERBLOOM_FAN_UP = key("shimmerbloom_fan_up");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_MUSHROOM = key("purple_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_MUSHROOM_TREE = key("purple_mushroom_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PURPLE_MUSHROOM_TREE_PLANTED = key("purple_mushroom_tree_planted");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SULFUR_BLOB = key("sulfur_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAND_BLOB = key("sand_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CALCITE_BLOB = key("calcite_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHIMMERING_VINES = key("shimmering_vines");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CELESTINE_CLUSTER = key("celestine_cluster");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARGE_CELESTINE = key("large_celestine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TERRACOTTA_BLOB = key("terracotta_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YELLOW_TERRACOTTA_BLOB = key("yellow_terracotta_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORANGE_TERRACOTTA_BLOB = key("orange_terracotta_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_TERRACOTTA_BLOB = key("red_terracotta_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARGE_AMBER = key("large_amber");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_BLOB = key("amber_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_DEPOSIT_BLOB = key("amber_deposit_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_CLUSTER = key("amber_cluster");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RESIN_LAYER_BLOB = key("resin_layer_blob");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {

        context.register(SHIMMERBLOOM, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.SHIMMERBLOOM.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false)))));

        registerWallFan(context, SHIMMERBLOOM_FAN_NORTH, Direction.NORTH);
        registerWallFan(context, SHIMMERBLOOM_FAN_SOUTH, Direction.SOUTH);
        registerWallFan(context, SHIMMERBLOOM_FAN_EAST, Direction.EAST);
        registerWallFan(context, SHIMMERBLOOM_FAN_WEST, Direction.WEST);

        context.register(PURPLE_MUSHROOM, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.PURPLE_MUSHROOM.get().defaultBlockState()))));

        registerUpFan(context);

        BlockPredicate treeReplaceable = BlockPredicate.matchesBlocks(List.of(
                ModBlocks.SHIMMERBLOOM.get(), ModBlocks.SHIMMERBLOOM_FAN.get(), ModBlocks.PURPLE_MUSHROOM.get()));

        context.register(PURPLE_MUSHROOM_TREE, new ConfiguredFeature<>(Feature.HUGE_FUNGUS,
                new HugeFungusConfiguration(
                        ModBlocks.LEPIDOLITE.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_STEM.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_BLOCK.get().defaultBlockState(),
                        ModBlocks.SHIMMERLIGHT.get().defaultBlockState(),
                        treeReplaceable,
                        false)));

        context.register(PURPLE_MUSHROOM_TREE_PLANTED, new ConfiguredFeature<>(Feature.HUGE_FUNGUS,
                new HugeFungusConfiguration(
                        ModBlocks.LEPIDOLITE.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_STEM.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_BLOCK.get().defaultBlockState(),
                        ModBlocks.SHIMMERLIGHT.get().defaultBlockState(),
                        treeReplaceable,
                        true)));

        context.register(SULFUR_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.SULFUR.defaultBlockState(),
                48)));

        context.register(SAND_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.SAND.defaultBlockState(),
                48)));

        context.register(CALCITE_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.CALCITE.defaultBlockState(),
                48)));

        context.register(SHIMMERING_VINES, new ConfiguredFeature<>(ModFeatures.SHIMMERING_VINES.get(), NoneFeatureConfiguration.INSTANCE));

        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);

        context.register(CELESTINE_CLUSTER, new ConfiguredFeature<>(Feature.SPELEOTHEM_CLUSTER,
                new SpeleothemClusterConfiguration(
                        ModBlocks.CELESTINE_BLOCK.get().defaultBlockState(),
                        ModBlocks.CELESTINE_SPIKE.get().defaultBlockState()
                                .setValue(SpeleothemBlock.THICKNESS, SpeleothemThickness.TIP)
                                .setValue(SpeleothemBlock.TIP_DIRECTION, Direction.UP)
                                .setValue(SpeleothemBlock.WATERLOGGED, false),
                        blocks.getOrThrow(BlockTags.DRIPSTONE_REPLACEABLE),
                        12,
                        UniformInt.of(3, 6),
                        UniformInt.of(2, 8),
                        1,
                        3,
                        UniformInt.of(2, 4),
                        UniformFloat.of(0.3f, 0.7f),
                        ClampedNormalFloat.of(0.1f, 0.3f, 0.1f, 0.9f),
                        0.1f,
                        3,
                        8)));

        context.register(LARGE_CELESTINE, new ConfiguredFeature<>(ModFeatures.LARGE_CELESTINE.get(),
                new LargeDripstoneConfiguration(
                        blocks.getOrThrow(BlockTags.DRIPSTONE_REPLACEABLE),
                        30,
                        ClampedInt.of(UniformInt.of(3, 19), 3, 16),
                        UniformFloat.of(0.4f, 2.0f),
                        0.33f,
                        UniformFloat.of(0.3f, 0.9f),
                        UniformFloat.of(0.4f, 1.0f),
                        UniformFloat.of(0.0f, 0.3f),
                        4,
                        0.6f)));

        context.register(TERRACOTTA_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.TERRACOTTA.defaultBlockState(),
                64)));

        context.register(YELLOW_TERRACOTTA_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.DYED_TERRACOTTA.pick(DyeColor.YELLOW).defaultBlockState(),
                64)));

        context.register(ORANGE_TERRACOTTA_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState(),
                64)));

        context.register(RED_TERRACOTTA_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.DYED_TERRACOTTA.pick(DyeColor.RED).defaultBlockState(),
                64)));

        context.register(AMBER_DEPOSIT_BLOB, new ConfiguredFeature<>(ModFeatures.AMBER_BLOB.get(),
                new AmberBlobConfiguration(6, 300)));

        context.register(AMBER_BLOB, new ConfiguredFeature<>(ModFeatures.AMBER_BLOB.get(),
                new AmberBlobConfiguration(8, 600)));

        context.register(RESIN_LAYER_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.RESIN_BLOCK.defaultBlockState(),
                64)));

        context.register(LARGE_AMBER, new ConfiguredFeature<>(ModFeatures.LARGE_AMBER.get(),
                new LargeDripstoneConfiguration(
                        blocks.getOrThrow(BlockTags.DRIPSTONE_REPLACEABLE),
                        30,
                        ClampedInt.of(UniformInt.of(3, 19), 3, 16),
                        UniformFloat.of(0.4f, 2.0f),
                        0.33f,
                        UniformFloat.of(0.3f, 0.9f),
                        UniformFloat.of(0.4f, 1.0f),
                        UniformFloat.of(0.0f, 0.3f),
                        4,
                        0.6f)));

        context.register(AMBER_CLUSTER, new ConfiguredFeature<>(ModFeatures.AMBER_CLUSTER.get(), NoneFeatureConfiguration.INSTANCE));
    }

    private static void registerUpFan(BootstrapContext<ConfiguredFeature<?, ?>> context) {

        context.register(SHIMMERBLOOM_FAN_UP, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.SHIMMERBLOOM_FAN.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false)))));
    }

    private static void registerWallFan(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, Direction facing) {

        context.register(key, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.SHIMMERBLOOM_WALL_FAN.get().defaultBlockState()
                        .setValue(BaseCoralWallFanBlock.FACING, facing)
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false)))));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String id) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }
}
