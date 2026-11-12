package net.trique.chromacore.worldgen;

import net.trique.chromacore.Constants;
import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.HugeFungusFeature;
import net.minecraft.world.level.levelgen.feature.LargeDripstoneFeature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;


public class ModConfiguredFeatures {

    public static final ResourceKey<Feature> SHIMMERBLOOM = key("shimmerbloom");
    public static final ResourceKey<Feature> SHIMMERBLOOM_FAN_NORTH = key("shimmerbloom_fan_north");
    public static final ResourceKey<Feature> SHIMMERBLOOM_FAN_SOUTH = key("shimmerbloom_fan_south");
    public static final ResourceKey<Feature> SHIMMERBLOOM_FAN_EAST = key("shimmerbloom_fan_east");
    public static final ResourceKey<Feature> SHIMMERBLOOM_FAN_WEST = key("shimmerbloom_fan_west");
    public static final ResourceKey<Feature> SHIMMERBLOOM_FAN_UP = key("shimmerbloom_fan_up");
    public static final ResourceKey<Feature> PURPLE_MUSHROOM = key("purple_mushroom");
    public static final ResourceKey<Feature> PURPLE_MUSHROOM_TREE = key("purple_mushroom_tree");
    public static final ResourceKey<Feature> PURPLE_MUSHROOM_TREE_PLANTED = key("purple_mushroom_tree_planted");
    public static final ResourceKey<Feature> SULFUR_BLOB = key("sulfur_blob");
    public static final ResourceKey<Feature> SAND_BLOB = key("sand_blob");
    public static final ResourceKey<Feature> CALCITE_BLOB = key("calcite_blob");
    public static final ResourceKey<Feature> SHIMMERING_VINES = key("shimmering_vines");
    public static final ResourceKey<Feature> SCORCHING_VINES = key("scorching_vines");
    public static final ResourceKey<Feature> SCORCHING_POPPY = key("scorching_poppy");
    public static final ResourceKey<Feature> SCORCHING_SHRUB = key("scorching_shrub");
    public static final ResourceKey<Feature> EMBER_STONE_BLOB = key("ember_stone_blob");
    public static final ResourceKey<Feature> EMBER_DEEPSLATE_BLOB = key("ember_deepslate_blob");
    public static final ResourceKey<Feature> CELESTINE_CLUSTER = key("celestine_cluster");
    public static final ResourceKey<Feature> LARGE_CELESTINE = key("large_celestine");
    public static final ResourceKey<Feature> RANDOM_GEM_VEIN = key("random_gem_vein");
    public static final ResourceKey<Feature> GRAVITIUM_CRYSTAL_BLOB = key("gravitium_crystal_blob");
    public static final ResourceKey<Feature> YASHARIUM_ORE = key("yasharium_ore");
    public static final ResourceKey<Feature> LARGE_GRAVITIUM = key("large_gravitium");
    public static final ResourceKey<Feature> LARGE_GRAVITIUM_HANGING = key("large_gravitium_hanging");
    public static final ResourceKey<Feature> EXTRA_LARGE_GRAVITIUM = key("extra_large_gravitium");
    public static final ResourceKey<Feature> EXTRA_LARGE_GRAVITIUM_HANGING = key("extra_large_gravitium_hanging");
    public static final ResourceKey<Feature> LARGE_NYXITE = key("large_nyxite");
    public static final ResourceKey<Feature> LARGE_NYXITE_HANGING = key("large_nyxite_hanging");
    public static final ResourceKey<Feature> EXTRA_LARGE_NYXITE = key("extra_large_nyxite");
    public static final ResourceKey<Feature> EXTRA_LARGE_NYXITE_HANGING = key("extra_large_nyxite_hanging");

    public static void bootstrap(BootstrapContext<Feature> context) {

        // schedule_tick starts the shimmerbloom sneeze cycle right after generation
        context.register(SHIMMERBLOOM, new SimpleBlockFeature(Holder.direct(BlockStateProvider.of(ModBlocks.SHIMMERBLOOM.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false))), true));

        registerWallFan(context, SHIMMERBLOOM_FAN_NORTH, Direction.NORTH);
        registerWallFan(context, SHIMMERBLOOM_FAN_SOUTH, Direction.SOUTH);
        registerWallFan(context, SHIMMERBLOOM_FAN_EAST, Direction.EAST);
        registerWallFan(context, SHIMMERBLOOM_FAN_WEST, Direction.WEST);

        context.register(PURPLE_MUSHROOM, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.PURPLE_MUSHROOM.get().defaultBlockState())));

        registerUpFan(context);

        BlockPredicate treeReplaceable = BlockPredicate.matchesBlocks(
                ModBlocks.SHIMMERBLOOM.get(), ModBlocks.SHIMMERBLOOM_FAN.get(), ModBlocks.PURPLE_MUSHROOM.get());

        context.register(PURPLE_MUSHROOM_TREE, new HugeFungusFeature(
                        ModBlocks.LEPIDOLITE.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_STEM.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_BLOCK.get().defaultBlockState(),
                        ModBlocks.SHIMMERLIGHT.get().defaultBlockState(),
                        treeReplaceable,
                        false));

        context.register(PURPLE_MUSHROOM_TREE_PLANTED, new HugeFungusFeature(
                        ModBlocks.LEPIDOLITE.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_STEM.get().defaultBlockState(),
                        ModBlocks.PURPLE_MUSHROOM_BLOCK.get().defaultBlockState(),
                        ModBlocks.SHIMMERLIGHT.get().defaultBlockState(),
                        treeReplaceable,
                        true));

        context.register(SULFUR_BLOB, new OreFeature(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.SULFUR.defaultBlockState(),
                48));

        context.register(SAND_BLOB, new OreFeature(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.SAND.defaultBlockState(),
                48));

        context.register(CALCITE_BLOB, new OreFeature(
                new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                Blocks.CALCITE.defaultBlockState(),
                48));

        context.register(SHIMMERING_VINES, new ShimmeringVinesFeature());

        // Ember Caves: the cave is scorchstone and blackstone (material_rule/ember_caves.json); big blobs of stone and
        // deepslate are carved back into it, and vanilla's own ore features fill those blobs.
        context.register(SCORCHING_VINES, new ScorchingVinesFeature());
        context.register(SCORCHING_POPPY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.SCORCHING_POPPY.get().defaultBlockState())));
        context.register(SCORCHING_SHRUB, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.SCORCHING_SHRUB.get().defaultBlockState())));
        context.register(EMBER_STONE_BLOB, new OreFeature(new BlockMatchTest(Blocks.BLACKSTONE), Blocks.STONE.defaultBlockState(), 64));
        context.register(EMBER_DEEPSLATE_BLOB, new OreFeature(new BlockMatchTest(Blocks.BLACKSTONE), Blocks.DEEPSLATE.defaultBlockState(), 64));

        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);

        context.register(CELESTINE_CLUSTER, new SpeleothemClusterFeature(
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
                        8));

        context.register(LARGE_CELESTINE, new LargeCelestineFeature(new LargeDripstoneFeature(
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

        // ---------------------------------------------------------------- Gravitium Valley (End)

        // gravitium crystal veins through the end stone, as citrine crystal blobs are in their caves
        context.register(GRAVITIUM_CRYSTAL_BLOB, new OreFeature(new BlockMatchTest(Blocks.END_STONE),
                ModBlocks.GRAVITIUM_BLOCK.get().defaultBlockState(), 20));
        // Large Citrine proportions: centre 5-6, edges 3-4, corners 1-2; half the edges and a quarter of the corners tipped
        BlockState gravitium = ModBlocks.GRAVITIUM_BLOCK.get().defaultBlockState();
        BlockState gravitiumCluster = ModBlocks.GRAVITIUM_CLUSTER.get().defaultBlockState();
        context.register(LARGE_GRAVITIUM, new LargeGravitiumFeature(gravitium, gravitiumCluster, false, 1, UniformInt.of(5, 6), 0.5F, 0.25F));
        context.register(LARGE_GRAVITIUM_HANGING, new LargeGravitiumFeature(gravitium, gravitiumCluster, true, 1, UniformInt.of(5, 6), 0.5F, 0.25F));
        // three times as wide and tall: a 9x9 footprint with a 16-20 block spire
        context.register(EXTRA_LARGE_GRAVITIUM, new LargeGravitiumFeature(gravitium, gravitiumCluster, false, 4, UniformInt.of(16, 20), 0.5F, 0.3F));
        context.register(EXTRA_LARGE_GRAVITIUM_HANGING, new LargeGravitiumFeature(gravitium, gravitiumCluster, true, 4, UniformInt.of(16, 20), 0.5F, 0.3F));
        // the same formations in nyxite, tipped with nyxite clusters
        BlockState nyxite = ModBlocks.NYXITE_BLOCK.get().defaultBlockState();
        BlockState nyxiteCluster = ModBlocks.NYXITE_CLUSTER.get().defaultBlockState();
        context.register(LARGE_NYXITE, new LargeGravitiumFeature(nyxite, nyxiteCluster, false, 1, UniformInt.of(5, 6), 0.5F, 0.25F));
        context.register(LARGE_NYXITE_HANGING, new LargeGravitiumFeature(nyxite, nyxiteCluster, true, 1, UniformInt.of(5, 6), 0.5F, 0.25F));
        context.register(EXTRA_LARGE_NYXITE, new LargeGravitiumFeature(nyxite, nyxiteCluster, false, 4, UniformInt.of(16, 20), 0.5F, 0.3F));
        context.register(EXTRA_LARGE_NYXITE_HANGING, new LargeGravitiumFeature(nyxite, nyxiteCluster, true, 4, UniformInt.of(16, 20), 0.5F, 0.3F));

        // iron-sized veins (9) of yasharium, only added to the Lush Caves
        context.register(YASHARIUM_ORE, new OreFeature(List.of(
                new BlockReplacement(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.YASHARIUM_ORE.get().defaultBlockState()),
                new BlockReplacement(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_YASHARIUM_ORE.get().defaultBlockState())),
                9));

        context.register(RANDOM_GEM_VEIN, new OreFeature(List.of(
                new BlockReplacement(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.RANDOM_GEM_VEIN.get().defaultBlockState()),
                new BlockReplacement(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_RANDOM_GEM_VEIN.get().defaultBlockState())),
                5));
    }

    private static void registerUpFan(BootstrapContext<Feature> context) {

        context.register(SHIMMERBLOOM_FAN_UP, new SimpleBlockFeature(Holder.direct(BlockStateProvider.of(ModBlocks.SHIMMERBLOOM_FAN.get().defaultBlockState()
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false))), true));
    }

    private static void registerWallFan(BootstrapContext<Feature> context, ResourceKey<Feature> key, Direction facing) {

        context.register(key, new SimpleBlockFeature(Holder.direct(BlockStateProvider.of(ModBlocks.SHIMMERBLOOM_WALL_FAN.get().defaultBlockState()
                        .setValue(BaseCoralWallFanBlock.FACING, facing)
                        .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false))), true));
    }

    private static ResourceKey<Feature> key(String id) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }
}
