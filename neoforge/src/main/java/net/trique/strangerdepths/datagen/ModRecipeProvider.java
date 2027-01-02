package net.trique.strangerdepths.datagen;

import java.util.function.Supplier;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.ItemLike;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.registry.ModBlocks;
import net.trique.strangerdepths.registry.ModItems;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    protected void buildRecipes() {

        StoneSet lepidolite = new StoneSet(ModBlocks.LEPIDOLITE, ModBlocks.LEPIDOLITE_STAIRS, ModBlocks.LEPIDOLITE_SLAB, ModBlocks.LEPIDOLITE_WALL);
        StoneSet polishedLepidolite = new StoneSet(ModBlocks.POLISHED_LEPIDOLITE, ModBlocks.POLISHED_LEPIDOLITE_STAIRS, ModBlocks.POLISHED_LEPIDOLITE_SLAB, ModBlocks.POLISHED_LEPIDOLITE_WALL);
        StoneSet lepidoliteBricks = new StoneSet(ModBlocks.LEPIDOLITE_BRICKS, ModBlocks.LEPIDOLITE_BRICK_STAIRS, ModBlocks.LEPIDOLITE_BRICK_SLAB, ModBlocks.LEPIDOLITE_BRICK_WALL);
        generateRecipes(lepidolite.family().chiseled(ModBlocks.CHISELED_LEPIDOLITE.get()).polished(ModBlocks.POLISHED_LEPIDOLITE.get()).getFamily(), FeatureFlags.VANILLA_SET);
        generateRecipes(polishedLepidolite.family().bricks(ModBlocks.LEPIDOLITE_BRICKS.get()).getFamily(), FeatureFlags.VANILLA_SET);
        generateRecipes(lepidoliteBricks.family().getFamily(), FeatureFlags.VANILLA_SET);
        stonecutting(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_LEPIDOLITE.get(), ModBlocks.LEPIDOLITE.get(), 1);
        stonecuttingSteps(lepidolite, polishedLepidolite, lepidoliteBricks);

        StoneSet yasharite = new StoneSet(ModBlocks.YASHARITE, ModBlocks.YASHARITE_STAIRS, ModBlocks.YASHARITE_SLAB, ModBlocks.YASHARITE_WALL);
        StoneSet polishedYasharite = new StoneSet(ModBlocks.POLISHED_YASHARITE, ModBlocks.POLISHED_YASHARITE_STAIRS, ModBlocks.POLISHED_YASHARITE_SLAB, ModBlocks.POLISHED_YASHARITE_WALL);
        StoneSet yashariteBricks = new StoneSet(ModBlocks.YASHARITE_BRICKS, ModBlocks.YASHARITE_BRICK_STAIRS, ModBlocks.YASHARITE_BRICK_SLAB, ModBlocks.YASHARITE_BRICK_WALL);
        generateRecipes(yasharite.family().polished(ModBlocks.POLISHED_YASHARITE.get()).getFamily(), FeatureFlags.VANILLA_SET);
        generateRecipes(polishedYasharite.family().bricks(ModBlocks.YASHARITE_BRICKS.get()).getFamily(), FeatureFlags.VANILLA_SET);
        generateRecipes(yashariteBricks.family().getFamily(), FeatureFlags.VANILLA_SET);
        stonecuttingSteps(yasharite, polishedYasharite, yashariteBricks);

        StoneSet scorchstone = new StoneSet(ModBlocks.SCORCHSTONE, ModBlocks.SCORCHSTONE_STAIRS, ModBlocks.SCORCHSTONE_SLAB, ModBlocks.SCORCHSTONE_WALL);
        generateRecipes(scorchstone.family().getFamily(), FeatureFlags.VANILLA_SET);
        stonecuttingSteps(scorchstone);

        smeltOre(ModItems.PHOENIXTONE_ORE.get(), ModItems.PHOENIXTONE.get(), "phoenixtone");
        smeltOre(ModItems.YASHARIUM_ORE.get(), ModItems.YASHARIUM.get(), "yasharium");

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
                .save(output, "strangerdepths:celestine_block_from_shards");

        shapeless(RecipeCategory.MISC, ModItems.CELESTINE_SHARD.get())
                .requires(ModItems.CELESTINE_SPIKE.get())
                .unlockedBy("has_celestine_spike", has(ModItems.CELESTINE_SPIKE.get()))
                .save(output);

        shapeless(RecipeCategory.COMBAT, ModItems.GHOST_ARROW.get())
                .requires(Items.ARROW)
                .requires(ModItems.GRAVITIUM.get())
                .unlockedBy("has_gravitium", has(ModItems.GRAVITIUM.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.GHOST_BOW.get())
                .define('G', ModItems.GRAVITIUM.get())
                .define('B', Items.BOW)
                .pattern(" G ")
                .pattern("GBG")
                .pattern(" G ")
                .unlockedBy("has_gravitium", has(ModItems.GRAVITIUM.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.SHADOWSTEP_DAGGER.get())
                .define('G', ModItems.GRAVITIUM.get())
                .define('S', Items.STICK)
                .pattern("  G")
                .pattern(" G ")
                .pattern("S  ")
                .unlockedBy("has_gravitium", has(ModItems.GRAVITIUM.get()))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.GRAVITIUM_BLOCK.get())
                .define('G', ModItems.GRAVITIUM.get())
                .pattern("GG")
                .pattern("GG")
                .unlockedBy("has_gravitium", has(ModItems.GRAVITIUM.get()))
                .save(output, "strangerdepths:gravitium_block_from_gems");

        shapeless(RecipeCategory.MISC, ModItems.GRAVITIUM.get(), 4)
                .requires(ModItems.GRAVITIUM_BLOCK.get())
                .unlockedBy("has_gravitium_block", has(ModItems.GRAVITIUM_BLOCK.get()))
                .save(output, "strangerdepths:gravitium_from_block");

        shaped(RecipeCategory.MISC, ModItems.YASHAR_EYE.get())
                .define('E', Items.ENDER_EYE)
                .define('Y', ModItems.YASHARIUM.get())
                .pattern(" Y ")
                .pattern("YEY")
                .pattern(" Y ")
                .unlockedBy("has_yasharium", has(ModItems.YASHARIUM.get()))
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.YASHAR_VISOR.get())
                .define('I', Items.IRON_INGOT)
                .define('Y', ModItems.YASHARIUM.get())
                .pattern(" I ")
                .pattern("YYY")
                .pattern(" I ")
                .unlockedBy("has_yasharium", has(ModItems.YASHARIUM.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.PHOENIX_WAND.get())
                .define('P', ModItems.PHOENIXTONE.get())
                .define('S', Items.STICK)
                .pattern(" P")
                .pattern("S ")
                .unlockedBy("has_phoenixtone", has(ModItems.PHOENIXTONE.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.CELESTINE_WAND.get())
                .define('C', ModItems.CELESTINE_SHARD.get())
                .define('S', Items.STICK)
                .pattern(" C")
                .pattern("S ")
                .unlockedBy("has_celestine_shard", has(ModItems.CELESTINE_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.CELESTINE_HAMMER.get())
                .define('I', Items.IRON_INGOT)
                .define('C', ModItems.CELESTINE_SHARD.get())
                .define('W', ModItems.CELESTINE_WAND.get())
                .pattern("IC")
                .pattern("WI")
                .unlockedBy("has_celestine_shard", has(ModItems.CELESTINE_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.CELESTINE_SHIELD.get())
                .define('C', ModItems.CELESTINE_SHARD.get())
                .define('I', Items.IRON_INGOT)
                .pattern(" C ")
                .pattern("CIC")
                .pattern(" C ")
                .unlockedBy("has_celestine_shard", has(ModItems.CELESTINE_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.SHIMMER_CAPSULE.get())
                .define('C', Items.COPPER_INGOT)
                .define('G', Items.GOLD_NUGGET)
                .define('B', Items.GLASS_BOTTLE)
                .pattern("CCC")
                .pattern("GBG")
                .pattern(" C ")
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output);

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

    /** For ores mined with silk touch: a furnace or, twice as fast, a blast furnace, as for vanilla's diamond ore. */
    private void smeltOre(ItemLike ore, ItemLike gem, String name) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ore), RecipeCategory.MISC, CookingBookCategory.MISC, gem, 1.0F, 200)
                .group(name)
                .unlockedBy(getHasName(ore), has(ore))
                .save(output, Constants.MOD_ID + ":" + name + "_from_smelting_" + name + "_ore");

        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ore), RecipeCategory.MISC, CookingBookCategory.MISC, gem, 1.0F, 100)
                .group(name)
                .unlockedBy(getHasName(ore), has(ore))
                .save(output, Constants.MOD_ID + ":" + name + "_from_blasting_" + name + "_ore");
    }

    /**
     * The working steps of one stone, roughest first. As in vanilla, the stonecutter cuts each step into its own
     * stairs, slab and wall, and straight into every later step.
     */
    private void stonecuttingSteps(StoneSet... steps) {
        for (int from = 0; from < steps.length; from++) {
            Block base = steps[from].block().get();
            for (int to = from; to < steps.length; to++) {
                StoneSet result = steps[to];
                if (to > from) {
                    stonecutting(RecipeCategory.BUILDING_BLOCKS, result.block().get(), base, 1);
                }
                stonecutting(RecipeCategory.BUILDING_BLOCKS, result.stairs().get(), base, 1);
                stonecutting(RecipeCategory.BUILDING_BLOCKS, result.slab().get(), base, 2);
                stonecutting(RecipeCategory.DECORATIONS, result.wall().get(), base, 1);
            }
        }
    }

    private void stonecutting(RecipeCategory category, ItemLike result, ItemLike base, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), category, result, count)
                .unlockedBy(getHasName(base), has(base))
                .save(output, Constants.MOD_ID + ":" + getConversionRecipeName(result, base) + "_stonecutting");
    }

    /** A full block with its stairs, slab and wall. */
    private record StoneSet(Supplier<Block> block, Supplier<Block> stairs, Supplier<Block> slab, Supplier<Block> wall) {

        private BlockFamily.Builder family() {
            return new BlockFamily.Builder(this.block.get()).stairs(this.stairs.get()).slab(this.slab.get()).wall(this.wall.get());
        }
    }
}
