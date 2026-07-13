package net.trique.chromacore.registry;

import net.trique.chromacore.Constants;
import net.trique.chromacore.block.CelestineSpikeBlock;
import net.trique.chromacore.block.PurpleMushroomBlock;
import net.trique.chromacore.block.ShimmerbloomBlock;
import net.trique.chromacore.block.ShimmerbloomFanBlock;
import net.trique.chromacore.block.ShimmerbloomWallFanBlock;
import net.trique.chromacore.block.ShimmeringVinesBlock;
import net.trique.chromacore.block.ShimmeringVinesPlantBlock;
import net.trique.chromacore.platform.Services;
import net.trique.chromacore.worldgen.ModConfiguredFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HugeMushroomBlock;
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

    public static final Supplier<Block> SHIMMERING_VINES = register("shimmering_vines", () -> new ShimmeringVinesBlock(shimmeringVinesProperties("shimmering_vines")));
    public static final Supplier<Block> SHIMMERING_VINES_PLANT = register("shimmering_vines_plant", () -> new ShimmeringVinesPlantBlock(shimmeringVinesPlantProperties("shimmering_vines_plant")));

    public static final Supplier<Block> CELESTINE_BLOCK = register("celestine_block", () -> new Block(celestineBlockProperties("celestine_block")));
    public static final Supplier<Block> CELESTINE_SPIKE = register("celestine_spike", () -> new CelestineSpikeBlock(CELESTINE_BLOCK.get().defaultBlockState(), celestineSpikeProperties("celestine_spike")));

    public static final Supplier<Block> AMBER_BLOCK = register("amber_block", () -> new Block(amberBlockProperties("amber_block")));
    public static final Supplier<Block> AMBER_CLUSTER = register("amber_cluster", () -> new AmethystClusterBlock(7.0f, 10.0f, amberClusterProperties("amber_cluster")));

    private static BlockBehaviour.Properties shimmerProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_MAGENTA)
                .forceSolidOn()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .noCollision()
                .sound(SoundType.FUNGUS)
                .strength(0.1f)
                .lightLevel(state -> 6);
    }

    private static BlockBehaviour.Properties shimmeringVinesProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_MAGENTA)
                .randomTicks()
                .noCollision()
                .instabreak()
                .sound(SoundType.WEEPING_VINES)
                .pushReaction(PushReaction.DESTROY)
                .lightLevel(state -> 2);
    }

    private static BlockBehaviour.Properties shimmeringVinesPlantProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_MAGENTA)
                .noCollision()
                .instabreak()
                .sound(SoundType.WEEPING_VINES)
                .pushReaction(PushReaction.DESTROY)
                .lightLevel(state -> 2);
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
                .pushReaction(PushReaction.DESTROY)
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
                .pushReaction(PushReaction.DESTROY)
                .isRedstoneConductor((state, level, pos) -> false)
                .lightLevel(state -> 2);
    }

    private static BlockBehaviour.Properties amberBlockProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_ORANGE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(SoundType.AMETHYST_CLUSTER)
                .requiresCorrectToolForDrops()
                .strength(1.5f, 1.0f)
                .lightLevel(state -> 6);
    }

    private static BlockBehaviour.Properties amberClusterProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_ORANGE)
                .forceSolidOn()
                .noOcclusion()
                .sound(SoundType.AMETHYST_CLUSTER)
                .strength(1.5f)
                .lightLevel(state -> 5)
                .pushReaction(PushReaction.DESTROY);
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
