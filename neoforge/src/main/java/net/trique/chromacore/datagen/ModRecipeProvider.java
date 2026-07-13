package net.trique.chromacore.datagen;

import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {

        BlockFamily lepidolite = new BlockFamily.Builder(ModBlocks.LEPIDOLITE.get())
                .stairs(ModBlocks.LEPIDOLITE_STAIRS.get())
                .slab(ModBlocks.LEPIDOLITE_SLAB.get())
                .wall(ModBlocks.LEPIDOLITE_WALL.get())
                .chiseled(ModBlocks.CHISELED_LEPIDOLITE.get())
                .polished(ModBlocks.POLISHED_LEPIDOLITE.get())
                .generateStonecutterRecipe()
                .getFamily();

        BlockFamily polishedLepidolite = new BlockFamily.Builder(ModBlocks.POLISHED_LEPIDOLITE.get())
                .stairs(ModBlocks.POLISHED_LEPIDOLITE_STAIRS.get())
                .slab(ModBlocks.POLISHED_LEPIDOLITE_SLAB.get())
                .wall(ModBlocks.POLISHED_LEPIDOLITE_WALL.get())
                .bricks(ModBlocks.LEPIDOLITE_BRICKS.get())
                .generateStonecutterRecipe()
                .getFamily();

        BlockFamily lepidoliteBricks = new BlockFamily.Builder(ModBlocks.LEPIDOLITE_BRICKS.get())
                .stairs(ModBlocks.LEPIDOLITE_BRICK_STAIRS.get())
                .slab(ModBlocks.LEPIDOLITE_BRICK_SLAB.get())
                .wall(ModBlocks.LEPIDOLITE_BRICK_WALL.get())
                .generateStonecutterRecipe()
                .getFamily();

        generateRecipes(lepidolite, FeatureFlags.VANILLA_SET);
        generateRecipes(polishedLepidolite, FeatureFlags.VANILLA_SET);
        generateRecipes(lepidoliteBricks, FeatureFlags.VANILLA_SET);

        ShapelessRecipeBuilder.shapeless(registries.lookupOrThrow(Registries.ITEM), RecipeCategory.FOOD, ModItems.SHIMMER.get())
                .requires(Items.GLASS_BOTTLE)
                .requires(ModItems.PURPLE_MUSHROOM.get())
                .requires(ModItems.SHIMMER_DUST.get())
                .unlockedBy("has_shimmer_dust", has(ModItems.SHIMMER_DUST.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(registries.lookupOrThrow(Registries.ITEM), RecipeCategory.DECORATIONS, ModItems.SHIMMERLIGHT.get())
                .pattern("DD")
                .pattern("DD")
                .define('D', ModItems.SHIMMER_DUST.get())
                .unlockedBy("has_shimmer_dust", has(ModItems.SHIMMER_DUST.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(registries.lookupOrThrow(Registries.ITEM), RecipeCategory.BUILDING_BLOCKS, ModItems.CELESTINE_BLOCK.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.CELESTINE_SPIKE.get())
                .unlockedBy("has_celestine_spike", has(ModItems.CELESTINE_SPIKE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(registries.lookupOrThrow(Registries.ITEM), RecipeCategory.BUILDING_BLOCKS, ModItems.CELESTINE_BLOCK.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.CELESTINE_SHARD.get())
                .unlockedBy("has_celestine_shard", has(ModItems.CELESTINE_SHARD.get()))
                .save(output, "chromacore:celestine_block_from_shards");

        ShapelessRecipeBuilder.shapeless(registries.lookupOrThrow(Registries.ITEM), RecipeCategory.MISC, ModItems.CELESTINE_SHARD.get())
                .requires(ModItems.CELESTINE_SPIKE.get())
                .unlockedBy("has_celestine_spike", has(ModItems.CELESTINE_SPIKE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(registries.lookupOrThrow(Registries.ITEM), RecipeCategory.BUILDING_BLOCKS, ModItems.AMBER_BLOCK.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.AMBER_SHARD.get())
                .unlockedBy("has_amber_shard", has(ModItems.AMBER_SHARD.get()))
                .save(output);
    }

    public static class Runner extends RecipeProvider.Runner {

        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Chromacore Recipes";
        }
    }
}
