package net.trique.strangerdepths.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.registry.ModBlocks;
import net.trique.strangerdepths.registry.ModBlockTags;

public class ModBlockTagsProvider extends BlockTagsProvider {

    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addStones();
        addPlants();
        addCrystalsAndOres();
        addYasharVisorHighlights();
    }

    private void addStones() {
        add(BlockTags.MINEABLE_WITH_PICKAXE,
                ModBlocks.LEPIDOLITE, ModBlocks.POLISHED_LEPIDOLITE, ModBlocks.CHISELED_LEPIDOLITE, ModBlocks.LEPIDOLITE_BRICKS,
                ModBlocks.YASHARITE, ModBlocks.POLISHED_YASHARITE, ModBlocks.YASHARITE_BRICKS,
                ModBlocks.SCORCHSTONE);

        List<Supplier<Block>> stairs = List.of(
                ModBlocks.LEPIDOLITE_STAIRS, ModBlocks.POLISHED_LEPIDOLITE_STAIRS, ModBlocks.LEPIDOLITE_BRICK_STAIRS,
                ModBlocks.YASHARITE_STAIRS, ModBlocks.POLISHED_YASHARITE_STAIRS, ModBlocks.YASHARITE_BRICK_STAIRS,
                ModBlocks.SCORCHSTONE_STAIRS);
        List<Supplier<Block>> slabs = List.of(
                ModBlocks.LEPIDOLITE_SLAB, ModBlocks.POLISHED_LEPIDOLITE_SLAB, ModBlocks.LEPIDOLITE_BRICK_SLAB,
                ModBlocks.YASHARITE_SLAB, ModBlocks.POLISHED_YASHARITE_SLAB, ModBlocks.YASHARITE_BRICK_SLAB,
                ModBlocks.SCORCHSTONE_SLAB);
        List<Supplier<Block>> walls = List.of(
                ModBlocks.LEPIDOLITE_WALL, ModBlocks.POLISHED_LEPIDOLITE_WALL, ModBlocks.LEPIDOLITE_BRICK_WALL,
                ModBlocks.YASHARITE_WALL, ModBlocks.POLISHED_YASHARITE_WALL, ModBlocks.YASHARITE_BRICK_WALL,
                ModBlocks.SCORCHSTONE_WALL);
        add(BlockTags.STAIRS, stairs);
        add(BlockTags.SLABS, slabs);
        add(BlockTags.WALLS, walls);
        add(BlockTags.MINEABLE_WITH_PICKAXE, stairs);
        add(BlockTags.MINEABLE_WITH_PICKAXE, slabs);
        add(BlockTags.MINEABLE_WITH_PICKAXE, walls);

        add(BlockTags.STONE_ORE_REPLACEABLES, ModBlocks.LEPIDOLITE);
    }

    private void addPlants() {
        add(BlockTags.MINEABLE_WITH_AXE, ModBlocks.PURPLE_MUSHROOM_BLOCK, ModBlocks.PURPLE_MUSHROOM_STEM);
        add(BlockTags.MINEABLE_WITH_HOE, ModBlocks.SHIMMERLIGHT);
        add(BlockTags.CLIMBABLE, ModBlocks.GLEAMING_VINES, ModBlocks.GLEAMING_VINES_PLANT,
                ModBlocks.SCORCHING_VINES, ModBlocks.SCORCHING_VINES_PLANT);
        add(BlockTags.SMALL_FLOWERS, ModBlocks.SCORCHING_POPPY);
        add(BlockTags.REPLACEABLE, ModBlocks.SCORCHING_SHRUB);

        // the lichen is in every tag vanilla's glow lichen is in
        for (TagKey<Block> tag : List.of(BlockTags.INSIDE_STEP_SOUND_BLOCKS, BlockTags.MINEABLE_WITH_AXE, BlockTags.REPLACEABLE,
                BlockTags.REPLACEABLE_BY_MUSHROOMS, BlockTags.REPLACEABLE_BY_TREES, BlockTags.SHEARS_MINOR_BREAKING_SPEED,
                BlockTags.SWORD_EFFICIENT, BlockTags.WASHED_AWAY_BY_FLUIDS)) {
            add(tag, ModBlocks.YASHARIUM_LICHEN);
        }
    }

    private void addCrystalsAndOres() {
        add(BlockTags.MINEABLE_WITH_PICKAXE,
                ModBlocks.CELESTINE_BLOCK, ModBlocks.CELESTINE_SPIKE, ModBlocks.WALL_CELESTINE_SPIKE,
                ModBlocks.GRAVITIUM_BLOCK, ModBlocks.GRAVITIUM_CLUSTER,
                ModBlocks.PHOENIXTONE_BLOCK, ModBlocks.PHOENIXTONE_ORE,
                ModBlocks.YASHARIUM_BLOCK, ModBlocks.YASHARIUM_ORE);
        add(BlockTags.NEEDS_IRON_TOOL, ModBlocks.PHOENIXTONE_ORE, ModBlocks.PHOENIXTONE_BLOCK, ModBlocks.YASHARIUM_BLOCK);
        add(BlockTags.NEEDS_STONE_TOOL, ModBlocks.YASHARIUM_ORE);
        // the ore tag of vanilla and the one that mods on both loaders share
        for (String namespace : List.of("minecraft", "c")) {
            add(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, "ores")), ModBlocks.PHOENIXTONE_ORE, ModBlocks.YASHARIUM_ORE);
        }
        add(BlockTags.SPELEOTHEMS, ModBlocks.CELESTINE_SPIKE);
        add(BlockTags.CRYSTAL_SOUND_BLOCKS, ModBlocks.GRAVITIUM_BLOCK, ModBlocks.GRAVITIUM_CLUSTER);
    }

    /** What the Yashar Visor and the Yasharium scan show: the common valuables of every mod, plus this mod's own. */
    private void addYasharVisorHighlights() {
        for (String name : List.of("ores", "chests", "barrels", "clusters",
                "storage_blocks/coal", "storage_blocks/emerald", "storage_blocks/diamond", "storage_blocks/copper",
                "storage_blocks/gold", "storage_blocks/redstone", "storage_blocks/iron", "storage_blocks/lapis",
                "storage_blocks/netherite", "storage_blocks/raw_copper", "storage_blocks/raw_gold", "storage_blocks/raw_iron")) {
            tag(ModBlockTags.YASHAR_VISOR_HIGHLIGHTED)
                    .addOptionalTag(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", name)));
        }
        for (String name : List.of("decorated_pot", "suspicious_gravel", "suspicious_sand")) {
            tag(ModBlockTags.YASHAR_VISOR_HIGHLIGHTED)
                    .add(ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(name)));
        }
        add(ModBlockTags.YASHAR_VISOR_HIGHLIGHTED, ModBlocks.YASHARIUM_ORE, ModBlocks.PHOENIXTONE_ORE,
                ModBlocks.YASHARIUM_BLOCK, ModBlocks.PHOENIXTONE_BLOCK, ModBlocks.CELESTINE_BLOCK, ModBlocks.GRAVITIUM_BLOCK);
    }

    @SafeVarargs
    private void add(TagKey<Block> tag, Supplier<Block>... blocks) {
        add(tag, List.of(blocks));
    }

    private void add(TagKey<Block> tag, List<Supplier<Block>> blocks) {
        for (Supplier<Block> block : blocks) {
            tag(tag).add(block.get().builtInRegistryHolder().key());
        }
    }
}
