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

        // Match the vanilla glow lichen's tool, replacement, sound and fluid behavior.
        for (String name : List.of("inside_step_sound_blocks", "mineable/axe", "replaceable",
                "replaceable_by_mushrooms", "replaceable_by_trees", "shears_minor_breaking_speed",
                "sword_efficient", "washed_away_by_fluids")) {
            tag(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.Identifier.withDefaultNamespace(name)))
                    .add(ModBlocks.YASHARIUM_LICHEN.get().builtInRegistryHolder().key());
        }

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

        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(keys(List.of(ModBlocks.CELESTINE_BLOCK, ModBlocks.CELESTINE_SPIKE, ModBlocks.WALL_CELESTINE_SPIKE)));
        tag(BlockTags.SPELEOTHEMS).add(ModBlocks.CELESTINE_SPIKE.get().builtInRegistryHolder().key());


        tag(BlockTags.CLIMBABLE).addAll(keys(List.of(ModBlocks.GLEAMING_VINES, ModBlocks.GLEAMING_VINES_PLANT)));
        tag(BlockTags.CLIMBABLE).addAll(keys(List.of(ModBlocks.SCORCHING_VINES, ModBlocks.SCORCHING_VINES_PLANT)));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.SCORCHSTONE.get().builtInRegistryHolder().key());
        tag(BlockTags.SMALL_FLOWERS).add(ModBlocks.SCORCHING_POPPY.get().builtInRegistryHolder().key());
        tag(BlockTags.REPLACEABLE).add(ModBlocks.SCORCHING_SHRUB.get().builtInRegistryHolder().key());

        List<ResourceKey<Block>> gemBlocks = keys(List.of(
                ModBlocks.PHOENIXTONE_BLOCK,
                ModBlocks.YASHARIUM_BLOCK
        ));

        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(keys(List.of(ModBlocks.GRAVITIUM_BLOCK, ModBlocks.GRAVITIUM_CLUSTER)));
        tag(BlockTags.CRYSTAL_SOUND_BLOCKS).addAll(keys(List.of(ModBlocks.GRAVITIUM_BLOCK, ModBlocks.GRAVITIUM_CLUSTER)));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.PHOENIXTONE_ORE.get().builtInRegistryHolder().key());
        tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.PHOENIXTONE_ORE.get().builtInRegistryHolder().key());

        List<ResourceKey<Block>> yashariumOres = keys(List.of(ModBlocks.YASHARIUM_ORE));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(yashariumOres);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(keys(List.of(
                ModBlocks.YASHARITE, ModBlocks.POLISHED_YASHARITE, ModBlocks.YASHARITE_BRICKS)));
        tag(BlockTags.NEEDS_STONE_TOOL).addAll(yashariumOres);

        tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(gemBlocks);
        tag(BlockTags.NEEDS_IRON_TOOL).addAll(gemBlocks);

        // Yashar Visor: the same valuables as Mythic Upgrades' Spelunker, plus this mod's ores and gem blocks.
        var highlighted = tag(net.trique.chromacore.registry.ModBlockTags.YASHAR_VISOR_HIGHLIGHTED);
        for (String common : List.of("ores", "chests", "barrels", "clusters",
                "storage_blocks/coal", "storage_blocks/emerald", "storage_blocks/diamond", "storage_blocks/copper",
                "storage_blocks/gold", "storage_blocks/redstone", "storage_blocks/iron", "storage_blocks/lapis",
                "storage_blocks/netherite", "storage_blocks/raw_copper", "storage_blocks/raw_gold", "storage_blocks/raw_iron")) {
            highlighted.addOptionalTag(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("c", common)));
        }
        highlighted.add(ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("decorated_pot")));
        highlighted.add(ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("suspicious_gravel")));
        highlighted.add(ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("suspicious_sand")));
        highlighted.addAll(keys(List.of(ModBlocks.YASHARIUM_ORE, ModBlocks.PHOENIXTONE_ORE,
                ModBlocks.YASHARIUM_BLOCK, ModBlocks.PHOENIXTONE_BLOCK, ModBlocks.CELESTINE_BLOCK, ModBlocks.GRAVITIUM_BLOCK)));
    }

    private static List<ResourceKey<Block>> keys(List<Supplier<Block>> blocks) {
        return blocks.stream().map(block -> block.get().builtInRegistryHolder().key()).collect(Collectors.toList());
    }
}
