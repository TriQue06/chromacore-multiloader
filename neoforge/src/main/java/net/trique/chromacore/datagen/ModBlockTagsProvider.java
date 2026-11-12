package net.trique.chromacore.datagen;

import net.trique.chromacore.Constants;
import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ModBlockTagsProvider extends BlockTagsProvider {

    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {

        List<ResourceKey<Block>> allBlocks = keys(List.of(
                ModBlocks.LEPIDOLITE,
                ModBlocks.POLISHED_LEPIDOLITE,
                ModBlocks.CHISELED_LEPIDOLITE,
                ModBlocks.LEPIDOLITE_BRICKS,
                ModBlocks.LEPIDOLITE_STAIRS,
                ModBlocks.LEPIDOLITE_SLAB,
                ModBlocks.LEPIDOLITE_WALL,
                ModBlocks.POLISHED_LEPIDOLITE_STAIRS,
                ModBlocks.POLISHED_LEPIDOLITE_SLAB,
                ModBlocks.POLISHED_LEPIDOLITE_WALL,
                ModBlocks.LEPIDOLITE_BRICK_STAIRS,
                ModBlocks.LEPIDOLITE_BRICK_SLAB,
                ModBlocks.LEPIDOLITE_BRICK_WALL
        ));

        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(allBlocks);

        tag(BlockTags.STAIRS).addAll(keys(List.of(ModBlocks.LEPIDOLITE_STAIRS, ModBlocks.POLISHED_LEPIDOLITE_STAIRS, ModBlocks.LEPIDOLITE_BRICK_STAIRS)));
        tag(BlockTags.SLABS).addAll(keys(List.of(ModBlocks.LEPIDOLITE_SLAB, ModBlocks.POLISHED_LEPIDOLITE_SLAB, ModBlocks.LEPIDOLITE_BRICK_SLAB)));
        tag(BlockTags.WALLS).addAll(keys(List.of(ModBlocks.LEPIDOLITE_WALL, ModBlocks.POLISHED_LEPIDOLITE_WALL, ModBlocks.LEPIDOLITE_BRICK_WALL)));

        tag(BlockTags.MINEABLE_WITH_AXE).addAll(keys(List.of(ModBlocks.PURPLE_MUSHROOM_BLOCK, ModBlocks.PURPLE_MUSHROOM_STEM)));

        tag(BlockTags.STONE_ORE_REPLACEABLES).add(ModBlocks.LEPIDOLITE.get().builtInRegistryHolder().key());

        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(keys(List.of(ModBlocks.CELESTINE_BLOCK, ModBlocks.CELESTINE_SPIKE)));
        tag(BlockTags.SPELEOTHEMS).add(ModBlocks.CELESTINE_SPIKE.get().builtInRegistryHolder().key());


        tag(BlockTags.CLIMBABLE).addAll(keys(List.of(ModBlocks.SHIMMERING_VINES, ModBlocks.SHIMMERING_VINES_PLANT)));
        tag(BlockTags.CLIMBABLE).addAll(keys(List.of(ModBlocks.SCORCHING_VINES, ModBlocks.SCORCHING_VINES_PLANT)));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.SCORCHSTONE.get().builtInRegistryHolder().key());
        tag(BlockTags.SMALL_FLOWERS).add(ModBlocks.SCORCHING_POPPY.get().builtInRegistryHolder().key());
        tag(BlockTags.REPLACEABLE).add(ModBlocks.SCORCHING_SHRUB.get().builtInRegistryHolder().key());

        List<ResourceKey<Block>> gemBlocks = keys(List.of(
                ModBlocks.NYXITE_BLOCK,
                ModBlocks.VENOMYTE_BLOCK,
                ModBlocks.PHOENIXTONE_BLOCK,
                ModBlocks.PRISMYTE_BLOCK,
                ModBlocks.YASHARIUM_BLOCK,
                ModBlocks.RANDOM_GEM_VEIN,
                ModBlocks.DEEPSLATE_RANDOM_GEM_VEIN
        ));

        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(keys(List.of(ModBlocks.GRAVITIUM_BLOCK, ModBlocks.GRAVITIUM_CLUSTER, ModBlocks.NYXITE_CLUSTER)));
        tag(BlockTags.CRYSTAL_SOUND_BLOCKS).addAll(keys(List.of(ModBlocks.GRAVITIUM_BLOCK, ModBlocks.GRAVITIUM_CLUSTER, ModBlocks.NYXITE_CLUSTER)));

        List<ResourceKey<Block>> yashariumOres = keys(List.of(ModBlocks.YASHARIUM_ORE, ModBlocks.DEEPSLATE_YASHARIUM_ORE));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(yashariumOres);
        tag(BlockTags.NEEDS_STONE_TOOL).addAll(yashariumOres);

        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(gemBlocks);
        tag(BlockTags.NEEDS_IRON_TOOL).addAll(gemBlocks);
    }

    private static List<ResourceKey<Block>> keys(List<Supplier<Block>> blocks) {
        return blocks.stream().map(block -> block.get().builtInRegistryHolder().key()).collect(Collectors.toList());
    }
}
