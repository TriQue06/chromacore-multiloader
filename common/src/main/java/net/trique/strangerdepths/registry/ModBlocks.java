package net.trique.strangerdepths.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.trique.strangerdepths.block.CelestineSpikeBlock;
import net.trique.strangerdepths.block.GleamingVinesBlock;
import net.trique.strangerdepths.block.GleamingVinesPlantBlock;
import net.trique.strangerdepths.block.GravitiumClusterBlock;
import net.trique.strangerdepths.block.PhoenixtoneOreBlock;
import net.trique.strangerdepths.block.PurpleMushroomBlock;
import net.trique.strangerdepths.block.ScorchingPoppyBlock;
import net.trique.strangerdepths.block.ScorchingShrubBlock;
import net.trique.strangerdepths.block.ScorchingVinesBlock;
import net.trique.strangerdepths.block.ScorchingVinesPlantBlock;
import net.trique.strangerdepths.block.ScorchstoneBlock;
import net.trique.strangerdepths.block.ShimmerbloomBlock;
import net.trique.strangerdepths.block.ShimmerbloomFanBlock;
import net.trique.strangerdepths.block.ShimmerbloomSneeze;
import net.trique.strangerdepths.block.ShimmerbloomWallFanBlock;
import net.trique.strangerdepths.block.WallCelestineSpikeBlock;
import net.trique.strangerdepths.block.YashariumOreBlock;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.platform.Services;
import net.trique.strangerdepths.worldgen.ModConfiguredFeatures;

public class ModBlocks {

    /** Light of both Celestine Spikes, and of the Celestine Block. */
    private static final int CELESTINE_LIGHT = 4;
    private static final int CELESTINE_BLOCK_LIGHT = 2;

    public static final Supplier<Block> LEPIDOLITE = register("lepidolite", () -> new Block(stoneProperties("lepidolite", MapColor.COLOR_PURPLE)));
    public static final Supplier<Block> POLISHED_LEPIDOLITE = register("polished_lepidolite", () -> new Block(copyProperties("polished_lepidolite", LEPIDOLITE)));
    public static final Supplier<Block> CHISELED_LEPIDOLITE = register("chiseled_lepidolite", () -> new Block(copyProperties("chiseled_lepidolite", LEPIDOLITE)));
    public static final Supplier<Block> LEPIDOLITE_BRICKS = register("lepidolite_bricks", () -> new Block(copyProperties("lepidolite_bricks", LEPIDOLITE)));

    public static final Supplier<Block> LEPIDOLITE_STAIRS = registerStairs("lepidolite_stairs", LEPIDOLITE);
    public static final Supplier<Block> LEPIDOLITE_SLAB = registerSlab("lepidolite_slab", LEPIDOLITE);
    public static final Supplier<Block> LEPIDOLITE_WALL = registerWall("lepidolite_wall", LEPIDOLITE);

    public static final Supplier<Block> POLISHED_LEPIDOLITE_STAIRS = registerStairs("polished_lepidolite_stairs", POLISHED_LEPIDOLITE);
    public static final Supplier<Block> POLISHED_LEPIDOLITE_SLAB = registerSlab("polished_lepidolite_slab", POLISHED_LEPIDOLITE);
    public static final Supplier<Block> POLISHED_LEPIDOLITE_WALL = registerWall("polished_lepidolite_wall", POLISHED_LEPIDOLITE);

    public static final Supplier<Block> LEPIDOLITE_BRICK_STAIRS = registerStairs("lepidolite_brick_stairs", LEPIDOLITE_BRICKS);
    public static final Supplier<Block> LEPIDOLITE_BRICK_SLAB = registerSlab("lepidolite_brick_slab", LEPIDOLITE_BRICKS);
    public static final Supplier<Block> LEPIDOLITE_BRICK_WALL = registerWall("lepidolite_brick_wall", LEPIDOLITE_BRICKS);

    public static final Supplier<Block> SHIMMERBLOOM = register("shimmerbloom", () -> new ShimmerbloomBlock(shimmerProperties("shimmerbloom")));
    public static final Supplier<Block> SHIMMERBLOOM_FAN = register("shimmerbloom_fan", () -> new ShimmerbloomFanBlock(shimmerProperties("shimmerbloom_fan")));
    public static final Supplier<Block> SHIMMERBLOOM_WALL_FAN = register("shimmerbloom_wall_fan", () -> new ShimmerbloomWallFanBlock(shimmerProperties("shimmerbloom_wall_fan")));

    public static final Supplier<Block> PURPLE_MUSHROOM = register("purple_mushroom", () -> new PurpleMushroomBlock(ModConfiguredFeatures.PURPLE_MUSHROOM_TREE_PLANTED, mushroomProperties("purple_mushroom")));
    public static final Supplier<Block> PURPLE_MUSHROOM_BLOCK = register("purple_mushroom_block", () -> new HugeMushroomBlock(hugeMushroomProperties("purple_mushroom_block")));
    public static final Supplier<Block> PURPLE_MUSHROOM_STEM = register("purple_mushroom_stem", () -> new HugeMushroomBlock(hugeMushroomProperties("purple_mushroom_stem")));

    public static final Supplier<Block> SHIMMERLIGHT = register("shimmerlight", () -> new Block(shimmerlightProperties("shimmerlight")));

    public static final Supplier<Block> GLEAMING_VINES = register("gleaming_vines", () -> new GleamingVinesBlock(vinesProperties("gleaming_vines", MapColor.COLOR_MAGENTA).randomTicks()));
    public static final Supplier<Block> GLEAMING_VINES_PLANT = register("gleaming_vines_plant", () -> new GleamingVinesPlantBlock(vinesProperties("gleaming_vines_plant", MapColor.COLOR_MAGENTA)));

    public static final Supplier<Block> YASHARITE = register("yasharite",
            () -> new Block(stoneProperties("yasharite", MapColor.TERRACOTTA_GREEN)));
    public static final Supplier<Block> POLISHED_YASHARITE = register("polished_yasharite",
            () -> new Block(copyProperties("polished_yasharite", YASHARITE)));
    public static final Supplier<Block> YASHARITE_BRICKS = register("yasharite_bricks",
            () -> new Block(copyProperties("yasharite_bricks", YASHARITE)));

    public static final Supplier<Block> YASHARITE_STAIRS = registerStairs("yasharite_stairs", YASHARITE);
    public static final Supplier<Block> YASHARITE_SLAB = registerSlab("yasharite_slab", YASHARITE);
    public static final Supplier<Block> YASHARITE_WALL = registerWall("yasharite_wall", YASHARITE);
    public static final Supplier<Block> POLISHED_YASHARITE_STAIRS = registerStairs("polished_yasharite_stairs", POLISHED_YASHARITE);
    public static final Supplier<Block> POLISHED_YASHARITE_SLAB = registerSlab("polished_yasharite_slab", POLISHED_YASHARITE);
    public static final Supplier<Block> POLISHED_YASHARITE_WALL = registerWall("polished_yasharite_wall", POLISHED_YASHARITE);
    public static final Supplier<Block> YASHARITE_BRICK_STAIRS = registerStairs("yasharite_brick_stairs", YASHARITE_BRICKS);
    public static final Supplier<Block> YASHARITE_BRICK_SLAB = registerSlab("yasharite_brick_slab", YASHARITE_BRICKS);
    public static final Supplier<Block> YASHARITE_BRICK_WALL = registerWall("yasharite_brick_wall", YASHARITE_BRICKS);

    // Scorching Caves stone: laid down by the scorching_caves material rule exactly like lepidolite in the Shimmer Caves
    public static final Supplier<Block> SCORCHSTONE = register("scorchstone", () -> new ScorchstoneBlock(copyProperties("scorchstone", LEPIDOLITE).mapColor(MapColor.TERRACOTTA_RED)));

    public static final Supplier<Block> SCORCHSTONE_STAIRS = registerStairs("scorchstone_stairs", SCORCHSTONE);
    public static final Supplier<Block> SCORCHSTONE_SLAB = registerSlab("scorchstone_slab", SCORCHSTONE);
    public static final Supplier<Block> SCORCHSTONE_WALL = registerWall("scorchstone_wall", SCORCHSTONE);

    // Scorching Caves ore: veins in scorchstone, 2-4 phoenixtone and lots of experience
    public static final Supplier<Block> PHOENIXTONE_ORE = register("phoenixtone_ore", () -> new PhoenixtoneOreBlock(UniformInt.of(15, 30),
            copyProperties("phoenixtone_ore", SCORCHSTONE).strength(3.0F, 3.0F).requiresCorrectToolForDrops()));

    // Scorching Caves plants: they glow faintly and only grow on scorchstone
    public static final Supplier<Block> SCORCHING_VINES = register("scorching_vines", () -> new ScorchingVinesBlock(vinesProperties("scorching_vines", MapColor.FIRE).randomTicks()));
    public static final Supplier<Block> SCORCHING_VINES_PLANT = register("scorching_vines_plant", () -> new ScorchingVinesPlantBlock(vinesProperties("scorching_vines_plant", MapColor.FIRE)));
    public static final Supplier<Block> SCORCHING_POPPY = register("scorching_poppy", () -> new ScorchingPoppyBlock(scorchingPlantProperties("scorching_poppy", SoundType.GRASS, 5)));
    public static final Supplier<Block> SCORCHING_SHRUB = register("scorching_shrub", () -> new ScorchingShrubBlock(scorchingPlantProperties("scorching_shrub", SoundType.NETHER_SPROUTS, 1).replaceable()));

    public static final Supplier<Block> CELESTINE_BLOCK = register("celestine_block", () -> new Block(celestineBlockProperties("celestine_block")));
    public static final Supplier<Block> CELESTINE_SPIKE = register("celestine_spike", () -> new CelestineSpikeBlock(CELESTINE_BLOCK.get().defaultBlockState(),
            celestineSpikeProperties("celestine_spike").randomTicks().offsetType(BlockBehaviour.OffsetType.XZ)));
    /** Sideways Celestine Spike, only placed by players. It has no random offset, which would pull it off its wall. */
    public static final Supplier<Block> WALL_CELESTINE_SPIKE = register("wall_celestine_spike", () -> new WallCelestineSpikeBlock(celestineSpikeProperties("wall_celestine_spike")));

    public static final Supplier<Block> GRAVITIUM_BLOCK = register("gravitium_block", () -> new RotatedPillarBlock(properties("gravitium_block", MapColor.TERRACOTTA_PURPLE)
            .sound(SoundType.AMETHYST).requiresCorrectToolForDrops().strength(1.5F, 6.0F)));
    public static final Supplier<Block> PHOENIXTONE_BLOCK = register("phoenixtone_block", () -> new Block(gemBlockProperties("phoenixtone_block", MapColor.COLOR_ORANGE)));
    public static final Supplier<Block> YASHARIUM_BLOCK = register("yasharium_block", () -> new Block(gemBlockProperties("yasharium_block", MapColor.EMERALD)));

    public static final Supplier<Block> GRAVITIUM_CLUSTER = register("gravitium_cluster", () -> new GravitiumClusterBlock(7.0F, 10.0F, gravitiumClusterProperties("gravitium_cluster")));

    public static final Supplier<Block> YASHARIUM_LICHEN = register("yasharium_lichen", () -> new GlowLichenBlock(
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.GLOW_LICHEN).setId(key("yasharium_lichen"))
                    .mapColor(MapColor.COLOR_GREEN).lightLevel(GlowLichenBlock.emission(9))));

    public static final Supplier<Block> YASHARIUM_ORE = register("yasharium_ore", () -> new YashariumOreBlock(UniformInt.of(20, 40), properties("yasharium_ore", MapColor.TERRACOTTA_GREEN).strength(3.0F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));

    private static BlockBehaviour.Properties gemBlockProperties(String id, MapColor color) {
        return properties(id, color)
                .strength(5.0F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static BlockBehaviour.Properties shimmerProperties(String id) {
        return properties(id, MapColor.COLOR_MAGENTA)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .noCollision()
                .sound(SoundType.FUNGUS)
                .strength(0.1f)
                .lightLevel(ShimmerbloomSneeze::lightLevel);
    }

    private static BlockBehaviour.Properties vinesProperties(String id, MapColor color) {
        return properties(id, color)
                .noCollision()
                .instabreak()
                .sound(SoundType.WEEPING_VINES)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> 3);
    }

    private static BlockBehaviour.Properties scorchingPlantProperties(String id, SoundType sound, int light) {
        return properties(id, MapColor.FIRE)
                .noCollision()
                .instabreak()
                .sound(sound)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> light);
    }

    private static BlockBehaviour.Properties shimmerlightProperties(String id) {
        return properties(id, MapColor.COLOR_MAGENTA)
                .strength(1.0f)
                .sound(SoundType.SHROOMLIGHT)
                .lightLevel(state -> 15);
    }

    private static BlockBehaviour.Properties mushroomProperties(String id) {
        return properties(id, MapColor.COLOR_PURPLE)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> 2);
    }

    private static BlockBehaviour.Properties celestineBlockProperties(String id) {
        return properties(id, MapColor.COLOR_LIGHT_BLUE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(SoundType.AMETHYST_CLUSTER)
                .requiresCorrectToolForDrops()
                .strength(1.5f, 1.0f)
                .lightLevel(state -> CELESTINE_BLOCK_LIGHT);
    }

    /** Shared by the standing and the sideways spike. */
    private static BlockBehaviour.Properties celestineSpikeProperties(String id) {
        return properties(id, MapColor.COLOR_LIGHT_BLUE)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .noOcclusion()
                .sound(SoundType.AMETHYST_CLUSTER)
                .strength(1.5F, 3.0F)
                .dynamicShape()
                .pushReaction(PushReaction.POPPED)
                .isRedstoneConductor((state, level, pos) -> false)
                .lightLevel(state -> CELESTINE_LIGHT);
    }

    private static BlockBehaviour.Properties gravitiumClusterProperties(String id) {
        return properties(id, MapColor.TERRACOTTA_PURPLE)
                .forceSolidOn()
                .noOcclusion()
                .sound(SoundType.AMETHYST_CLUSTER)
                .strength(1.5F)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> 3);
    }

    private static BlockBehaviour.Properties hugeMushroomProperties(String id) {
        return properties(id, MapColor.COLOR_PURPLE)
                .strength(0.2f)
                .sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties stoneProperties(String id, MapColor color) {
        return properties(id, color)
                .sound(SoundType.CINNABAR)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5f, 6.0f);
    }

    private static BlockBehaviour.Properties properties(String id, MapColor color) {
        return BlockBehaviour.Properties.of().setId(key(id)).mapColor(color);
    }

    private static BlockBehaviour.Properties copyProperties(String id, Supplier<Block> base) {
        return BlockBehaviour.Properties.ofLegacyCopy(base.get()).setId(key(id));
    }

    private static Supplier<Block> registerStairs(String id, Supplier<Block> base) {
        return register(id, () -> new StairBlock(base.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(base.get()).setId(key(id))));
    }

    private static Supplier<Block> registerSlab(String id, Supplier<Block> base) {
        return register(id, () -> new SlabBlock(copyProperties(id, base)));
    }

    private static Supplier<Block> registerWall(String id, Supplier<Block> base) {
        return register(id, () -> new WallBlock(copyProperties(id, base).forceSolidOn()));
    }

    private static ResourceKey<Block> key(String id) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }

    private static <T extends Block> Supplier<T> register(String id, Supplier<T> block) {
        return Services.REGISTRY.registerBlock(id, block);
    }

    public static void init() {
    }
}
