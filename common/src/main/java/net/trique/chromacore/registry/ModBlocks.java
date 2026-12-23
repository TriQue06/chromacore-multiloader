package net.trique.chromacore.registry;

import net.trique.chromacore.Constants;
import net.trique.chromacore.block.CelestineSpikeBlock;
import net.trique.chromacore.block.WallCelestineSpikeBlock;
import net.trique.chromacore.block.GravitiumClusterBlock;
import net.trique.chromacore.block.PhoenixtoneOreBlock;
import net.trique.chromacore.block.YashariumOreBlock;
import net.trique.chromacore.block.PurpleMushroomBlock;
import net.trique.chromacore.block.ScorchstoneBlock;
import net.trique.chromacore.block.ScorchingPoppyBlock;
import net.trique.chromacore.block.ScorchingShrubBlock;
import net.trique.chromacore.block.ScorchingVinesBlock;
import net.trique.chromacore.block.ScorchingVinesPlantBlock;
import net.trique.chromacore.block.ShimmerbloomBlock;
import net.trique.chromacore.block.ShimmerbloomSneeze;
import net.trique.chromacore.block.ShimmerbloomFanBlock;
import net.trique.chromacore.block.ShimmerbloomWallFanBlock;
import net.trique.chromacore.block.GleamingVinesBlock;
import net.trique.chromacore.block.GleamingVinesPlantBlock;
import net.trique.chromacore.platform.Services;
import net.trique.chromacore.worldgen.ModConfiguredFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Supplier;

public class ModBlocks {

    public static final Supplier<Block> LEPIDOLITE = register("lepidolite", () -> new Block(baseProperties("lepidolite")));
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

    public static final Supplier<Block> GLEAMING_VINES = register("gleaming_vines", () -> new GleamingVinesBlock(gleamingVinesProperties("gleaming_vines")));
    public static final Supplier<Block> GLEAMING_VINES_PLANT = register("gleaming_vines_plant", () -> new GleamingVinesPlantBlock(gleamingVinesPlantProperties("gleaming_vines_plant")));

    public static final Supplier<Block> YASHARITE = register("yasharite",
            () -> new Block(baseProperties("yasharite").mapColor(MapColor.TERRACOTTA_GREEN)));
    public static final Supplier<Block> POLISHED_YASHARITE = register("polished_yasharite",
            () -> new Block(copyProperties("polished_yasharite", YASHARITE)));
    public static final Supplier<Block> YASHARITE_BRICKS = register("yasharite_bricks",
            () -> new Block(copyProperties("yasharite_bricks", YASHARITE)));

    // Scorching Caves stone: laid down by the scorching_caves material rule exactly like lepidolite in the Shimmer Caves
    public static final Supplier<Block> SCORCHSTONE = register("scorchstone", () -> new ScorchstoneBlock(BlockBehaviour.Properties.ofLegacyCopy(LEPIDOLITE.get())
            .setId(key("scorchstone")).mapColor(MapColor.TERRACOTTA_RED)));

    // Scorching Caves plants: vines and shrub glow at light level 5, the poppy at 7; all only grow on scorchstone
    // Scorching Caves ore: veins in scorchstone, 2-4 phoenixtone and lots of experience
    public static final Supplier<Block> PHOENIXTONE_ORE = register("phoenixtone_ore", () -> new PhoenixtoneOreBlock(UniformInt.of(15, 30),
            BlockBehaviour.Properties.ofLegacyCopy(SCORCHSTONE.get()).setId(key("phoenixtone_ore")).strength(3.0F, 3.0F).requiresCorrectToolForDrops()));

    public static final Supplier<Block> SCORCHING_VINES = register("scorching_vines", () -> new ScorchingVinesBlock(scorchingVinesProperties("scorching_vines", true)));
    public static final Supplier<Block> SCORCHING_VINES_PLANT = register("scorching_vines_plant", () -> new ScorchingVinesPlantBlock(scorchingVinesProperties("scorching_vines_plant", false)));
    public static final Supplier<Block> SCORCHING_POPPY = register("scorching_poppy", () -> new ScorchingPoppyBlock(scorchingPlantProperties("scorching_poppy", false)));
    public static final Supplier<Block> SCORCHING_SHRUB = register("scorching_shrub", () -> new ScorchingShrubBlock(scorchingPlantProperties("scorching_shrub", true)));

    public static final Supplier<Block> CELESTINE_BLOCK = register("celestine_block", () -> new Block(celestineBlockProperties("celestine_block")));
    public static final Supplier<Block> CELESTINE_SPIKE = register("celestine_spike", () -> new CelestineSpikeBlock(CELESTINE_BLOCK.get().defaultBlockState(), celestineSpikeProperties("celestine_spike")));
    /** Sideways Celestine Spike, only placed by players (see WallCelestineSpikeBlock). */
    public static final Supplier<Block> WALL_CELESTINE_SPIKE = register("wall_celestine_spike", () -> new WallCelestineSpikeBlock(wallCelestineSpikeProperties("wall_celestine_spike")));


    public static final Supplier<Block> GRAVITIUM_BLOCK = register("gravitium_block", () -> new RotatedPillarBlock(crystalBlockProperties("gravitium_block", MapColor.TERRACOTTA_PURPLE)));
    public static final Supplier<Block> PHOENIXTONE_BLOCK = register("phoenixtone_block", () -> new Block(gemBlockProperties("phoenixtone_block", MapColor.COLOR_ORANGE)));
    public static final Supplier<Block> YASHARIUM_BLOCK = register("yasharium_block", () -> new Block(gemBlockProperties("yasharium_block", MapColor.EMERALD)));

    public static final Supplier<Block> GRAVITIUM_CLUSTER = register("gravitium_cluster", () -> new GravitiumClusterBlock(7.0F, 10.0F, gravitiumClusterProperties("gravitium_cluster")));

    public static final Supplier<Block> YASHARIUM_LICHEN = register("yasharium_lichen", () -> new GlowLichenBlock(
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.GLOW_LICHEN).setId(key("yasharium_lichen"))
                    .mapColor(MapColor.COLOR_GREEN).lightLevel(GlowLichenBlock.emission(9))));

    public static final Supplier<Block> YASHARIUM_ORE = register("yasharium_ore", () -> new YashariumOreBlock(UniformInt.of(20, 40), gemVeinProperties("yasharium_ore", MapColor.TERRACOTTA_GREEN, 3.0f, SoundType.STONE)));


    private static BlockBehaviour.Properties gemBlockProperties(String id, MapColor color) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(color)
                .strength(5.0F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static BlockBehaviour.Properties gemVeinProperties(String id, MapColor color, float hardness, SoundType sound) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(color)
                .strength(hardness, 3.0F)
                .requiresCorrectToolForDrops()
                .sound(sound);
    }

    private static BlockBehaviour.Properties shimmerProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_MAGENTA)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .noCollision()
                .sound(SoundType.FUNGUS)
                .strength(0.1f)
                .lightLevel(ShimmerbloomSneeze::lightLevel);
    }

    private static BlockBehaviour.Properties gleamingVinesProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_MAGENTA)
                .randomTicks()
                .noCollision()
                .instabreak()
                .sound(SoundType.WEEPING_VINES)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> 3);
    }

    private static BlockBehaviour.Properties gleamingVinesPlantProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_MAGENTA)
                .noCollision()
                .instabreak()
                .sound(SoundType.WEEPING_VINES)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> 3);
    }

    private static final int SCORCHING_LIGHT = 3;
    private static final int SCORCHING_POPPY_LIGHT = 5;

    private static BlockBehaviour.Properties scorchingVinesProperties(String id, boolean head) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.FIRE)
                .noCollision()
                .instabreak()
                .sound(SoundType.WEEPING_VINES)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> SCORCHING_LIGHT);
        return head ? properties.randomTicks() : properties;
    }

    private static BlockBehaviour.Properties scorchingPlantProperties(String id, boolean replaceable) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.FIRE)
                .noCollision()
                .instabreak()
                .sound(replaceable ? SoundType.NETHER_SPROUTS : SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> replaceable ? 1 : SCORCHING_POPPY_LIGHT);
        return replaceable ? properties.replaceable() : properties;
    }

    private static BlockBehaviour.Properties shimmerlightProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_MAGENTA)
                .strength(1.0f)
                .sound(SoundType.SHROOMLIGHT)
                .lightLevel(state -> 15);
    }

    private static BlockBehaviour.Properties mushroomProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_PURPLE)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> 1);
    }

    private static BlockBehaviour.Properties celestineBlockProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(SoundType.AMETHYST_CLUSTER)
                .requiresCorrectToolForDrops()
                .strength(1.5f, 1.0f);
    }

    /** The vertical spike's properties, minus the random sideways offset (it would come loose from its wall). */
    private static BlockBehaviour.Properties wallCelestineSpikeProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .noOcclusion()
                .sound(SoundType.AMETHYST_CLUSTER)
                .strength(1.5f, 3.0f)
                .dynamicShape()
                .pushReaction(PushReaction.POPPED)
                .isRedstoneConductor((state, level, pos) -> false)
                .lightLevel(state -> 3);
    }

    private static BlockBehaviour.Properties celestineSpikeProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .noOcclusion()
                .sound(SoundType.AMETHYST_CLUSTER)
                .randomTicks()
                .strength(1.5f, 3.0f)
                .dynamicShape()
                .offsetType(OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
                .isRedstoneConductor((state, level, pos) -> false)
                .lightLevel(state -> 3);
    }

    /** Crystal blocks (gravitium): amethyst-like material and sounds. */
    private static BlockBehaviour.Properties crystalBlockProperties(String id, MapColor color) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(color)
                .sound(SoundType.AMETHYST)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F);
    }

    private static BlockBehaviour.Properties gravitiumClusterProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.TERRACOTTA_PURPLE)
                .forceSolidOn()
                .noOcclusion()
                .sound(SoundType.AMETHYST_CLUSTER)
                .strength(1.5F)
                .pushReaction(PushReaction.POPPED)
                .lightLevel(state -> 3);
    }

    private static BlockBehaviour.Properties hugeMushroomProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(0.2f)
                .sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties baseProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .sound(SoundType.CINNABAR)
                .mapColor(MapColor.COLOR_PURPLE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5f, 6.0f);
    }

    private static BlockBehaviour.Properties copyProperties(String id, Supplier<Block> base) {
        return BlockBehaviour.Properties.ofLegacyCopy(base.get()).setId(key(id));
    }

    private static Supplier<Block> registerStairs(String id, Supplier<Block> base) {
        return register(id, () -> new StairBlock(base.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(base.get()).setId(key(id))));
    }

    private static Supplier<Block> registerSlab(String id, Supplier<Block> base) {
        return register(id, () -> new SlabBlock(BlockBehaviour.Properties.ofLegacyCopy(base.get()).setId(key(id))));
    }

    private static Supplier<Block> registerWall(String id, Supplier<Block> base) {
        return register(id, () -> new WallBlock(BlockBehaviour.Properties.ofLegacyCopy(base.get()).setId(key(id)).forceSolidOn()));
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
