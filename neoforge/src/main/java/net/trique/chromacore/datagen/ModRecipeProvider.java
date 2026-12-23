package net.trique.chromacore.datagen;

import net.trique.chromacore.Constants;
import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    protected void buildRecipes() {

        BlockFamily lepidolite = new BlockFamily.Builder(ModBlocks.LEPIDOLITE.get())
                .stairs(ModBlocks.LEPIDOLITE_STAIRS.get())
                .slab(ModBlocks.LEPIDOLITE_SLAB.get())
                .wall(ModBlocks.LEPIDOLITE_WALL.get())
                .chiseled(ModBlocks.CHISELED_LEPIDOLITE.get())
                .polished(ModBlocks.POLISHED_LEPIDOLITE.get())
                .getFamily();

        BlockFamily polishedLepidolite = new BlockFamily.Builder(ModBlocks.POLISHED_LEPIDOLITE.get())
                .stairs(ModBlocks.POLISHED_LEPIDOLITE_STAIRS.get())
                .slab(ModBlocks.POLISHED_LEPIDOLITE_SLAB.get())
                .wall(ModBlocks.POLISHED_LEPIDOLITE_WALL.get())
                .bricks(ModBlocks.LEPIDOLITE_BRICKS.get())
                .getFamily();

        BlockFamily lepidoliteBricks = new BlockFamily.Builder(ModBlocks.LEPIDOLITE_BRICKS.get())
                .stairs(ModBlocks.LEPIDOLITE_BRICK_STAIRS.get())
                .slab(ModBlocks.LEPIDOLITE_BRICK_SLAB.get())
                .wall(ModBlocks.LEPIDOLITE_BRICK_WALL.get())
                .getFamily();

        generateRecipes(lepidolite, FeatureFlags.VANILLA_SET);
        generateRecipes(polishedLepidolite, FeatureFlags.VANILLA_SET);
        generateRecipes(lepidoliteBricks, FeatureFlags.VANILLA_SET);
        generateRecipes(new BlockFamily.Builder(ModBlocks.YASHARITE.get())
                .polished(ModBlocks.POLISHED_YASHARITE.get())
                .getFamily(), FeatureFlags.VANILLA_SET);
        generateRecipes(new BlockFamily.Builder(ModBlocks.POLISHED_YASHARITE.get())
                .bricks(ModBlocks.YASHARITE_BRICKS.get())
                .getFamily(), FeatureFlags.VANILLA_SET);

        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.LEPIDOLITE_STAIRS.get(), ModItems.LEPIDOLITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.LEPIDOLITE_SLAB.get(), ModItems.LEPIDOLITE.get(), 2);
        stonecutting(RecipeCategory.DECORATIONS, ModItems.LEPIDOLITE_WALL.get(), ModItems.LEPIDOLITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.CHISELED_LEPIDOLITE.get(), ModItems.LEPIDOLITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.POLISHED_LEPIDOLITE.get(), ModItems.LEPIDOLITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.POLISHED_LEPIDOLITE_STAIRS.get(), ModItems.POLISHED_LEPIDOLITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.POLISHED_LEPIDOLITE_SLAB.get(), ModItems.POLISHED_LEPIDOLITE.get(), 2);
        stonecutting(RecipeCategory.DECORATIONS, ModItems.POLISHED_LEPIDOLITE_WALL.get(), ModItems.POLISHED_LEPIDOLITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.LEPIDOLITE_BRICKS.get(), ModItems.POLISHED_LEPIDOLITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.LEPIDOLITE_BRICK_STAIRS.get(), ModItems.LEPIDOLITE_BRICKS.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.LEPIDOLITE_BRICK_SLAB.get(), ModItems.LEPIDOLITE_BRICKS.get(), 2);
        stonecutting(RecipeCategory.DECORATIONS, ModItems.LEPIDOLITE_BRICK_WALL.get(), ModItems.LEPIDOLITE_BRICKS.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.POLISHED_YASHARITE.get(), ModItems.YASHARITE.get(), 1);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModItems.YASHARITE_BRICKS.get(), ModItems.POLISHED_YASHARITE.get(), 1);

        shapeless(RecipeCategory.FOOD, ModItems.SHIMMER.get())
                .requires(Items.GLASS_BOTTLE)
                .requires(ModItems.PURPLE_MUSHROOM.get())
                .requires(ModItems.SHIMMER_DUST.get())
                .unlockedBy("has_shimmer_dust", has(ModItems.SHIMMER_DUST.get()))
                .save(output);

        shaped(RecipeCategory.DECORATIONS, ModItems.SHIMMERLIGHT.get())
                .pattern("DD")
                .pattern("DD")
                .define('D', ModItems.SHIMMER_DUST.get())
                .unlockedBy("has_shimmer_dust", has(ModItems.SHIMMER_DUST.get()))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.CELESTINE_BLOCK.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.CELESTINE_SPIKE.get())
                .unlockedBy("has_celestine_spike", has(ModItems.CELESTINE_SPIKE.get()))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.CELESTINE_BLOCK.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.CELESTINE_SHARD.get())
                .unlockedBy("has_celestine_shard", has(ModItems.CELESTINE_SHARD.get()))
                .save(output, "chromacore:celestine_block_from_shards");

        shapeless(RecipeCategory.MISC, ModItems.CELESTINE_SHARD.get())
                .requires(ModItems.CELESTINE_SPIKE.get())
                .unlockedBy("has_celestine_spike", has(ModItems.CELESTINE_SPIKE.get()))
                .save(output);

        makeStorageRecipes(ModItems.GRAVITIUM.get(), ModItems.GRAVITIUM_BLOCK.get(), "gravitium");
        makeStorageRecipes(ModItems.PHOENIXTONE.get(), ModItems.PHOENIXTONE_BLOCK.get(), "phoenixtone");
        makeStorageRecipes(ModItems.YASHARIUM.get(), ModItems.YASHARIUM_BLOCK.get(), "yasharium");

    }

    private void makeStorageRecipes(ItemLike gem, ItemLike block, String name) {
        shaped(RecipeCategory.BUILDING_BLOCKS, block)
                .define('#', gem)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_" + name, has(gem))
                .save(output, Constants.MOD_ID + ":" + name + "_block_from_gems");

        shapeless(RecipeCategory.MISC, gem, 9)
                .requires(block)
                .unlockedBy("has_" + name + "_block", has(block))
                .save(output, Constants.MOD_ID + ":" + name + "_from_block");
    }

    private void stonecutting(RecipeCategory category, ItemLike result, ItemLike base, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), category, result, count)
                .unlockedBy(getHasName(base), has(base))
                .save(output, Constants.MOD_ID + ":" + getConversionRecipeName(result, base) + "_stonecutting");
    }
}
