package net.trique.chromacore.datagen;

import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ModBlockLootSubProvider extends BlockLootSubProvider {

    public ModBlockLootSubProvider(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override
    protected void generate() {

        List<Block> selfDropping = List.of(
                ModBlocks.LEPIDOLITE.get(),
                ModBlocks.POLISHED_LEPIDOLITE.get(),
                ModBlocks.CHISELED_LEPIDOLITE.get(),
                ModBlocks.LEPIDOLITE_BRICKS.get(),
                ModBlocks.LEPIDOLITE_STAIRS.get(),
                ModBlocks.LEPIDOLITE_WALL.get(),
                ModBlocks.POLISHED_LEPIDOLITE_STAIRS.get(),
                ModBlocks.POLISHED_LEPIDOLITE_WALL.get(),
                ModBlocks.LEPIDOLITE_BRICK_STAIRS.get(),
                ModBlocks.LEPIDOLITE_BRICK_WALL.get(),
                ModBlocks.PURPLE_MUSHROOM.get(),
                ModBlocks.SHIMMERLIGHT.get(),
                ModBlocks.CELESTINE_BLOCK.get(),
                ModBlocks.CELESTINE_SPIKE.get(),
                ModBlocks.NYXITE_BLOCK.get(),
                ModBlocks.VENOMYTE_BLOCK.get(),
                ModBlocks.PHOENIXTONE_BLOCK.get(),
                ModBlocks.PRISMYTE_BLOCK.get(),
                ModBlocks.YASHARIUM_BLOCK.get()
        );

        for (Block block : selfDropping) {
            dropSelf(block);
        }

        add(ModBlocks.LEPIDOLITE_SLAB.get(), this::createSlabItemTable);
        add(ModBlocks.POLISHED_LEPIDOLITE_SLAB.get(), this::createSlabItemTable);
        add(ModBlocks.LEPIDOLITE_BRICK_SLAB.get(), this::createSlabItemTable);

        add(ModBlocks.SHIMMERBLOOM.get(), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM.get()));
        add(ModBlocks.SHIMMERBLOOM_FAN.get(), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM_FAN.get()));
        add(ModBlocks.SHIMMERBLOOM_WALL_FAN.get(), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM_FAN.get()));

        add(ModBlocks.PURPLE_MUSHROOM_BLOCK.get(), block -> createMushroomBlockDrop(block, ModBlocks.PURPLE_MUSHROOM.get()));
        dropWhenSilkTouch(ModBlocks.PURPLE_MUSHROOM_STEM.get());

        addNetherVinesDropTable(ModBlocks.SHIMMERING_VINES.get(), ModBlocks.SHIMMERING_VINES_PLANT.get());

        addNetherVinesDropTable(ModBlocks.SCORCHING_VINES.get(), ModBlocks.SCORCHING_VINES_PLANT.get());
        dropSelf(ModBlocks.SCORCHSTONE.get());
        dropSelf(ModBlocks.SCORCHING_POPPY.get());
        add(ModBlocks.SCORCHING_SHRUB.get(), createShearsOnlyDrop(ModBlocks.SCORCHING_SHRUB.get()));

        dropSelf(ModBlocks.GRAVITIUM_BLOCK.get());
        // silk touch keeps the cluster; otherwise 2-4 gravitium
        add(ModBlocks.GRAVITIUM_CLUSTER.get(), block -> createSilkTouchDispatchTable(block,
                applyExplosionDecay(block, LootItem.lootTableItem(ModItems.GRAVITIUM.get())
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))));
        // silk touch keeps the cluster; otherwise 2-4 nyxite
        add(ModBlocks.NYXITE_CLUSTER.get(), block -> createSilkTouchDispatchTable(block,
                applyExplosionDecay(block, LootItem.lootTableItem(ModItems.NYXITE.get())
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))));

        add(ModBlocks.YASHARIUM_ORE.get(), block -> createOreDrop(block, ModItems.YASHARIUM.get()));
        add(ModBlocks.DEEPSLATE_YASHARIUM_ORE.get(), block -> createOreDrop(block, ModItems.YASHARIUM.get()));

        add(ModBlocks.RANDOM_GEM_VEIN.get(), block -> createRandomOreDrop(gems()));
        add(ModBlocks.DEEPSLATE_RANDOM_GEM_VEIN.get(), block -> createRandomOreDrop(gems()));
    }

    private static Item[] gems() {
        return new Item[] {
                ModItems.NYXITE.get(),
                ModItems.VENOMYTE.get(),
                ModItems.PHOENIXTONE.get(),
                ModItems.PRISMYTE.get(),
                ModItems.GRAVITIUM.get(),
                ModItems.YASHARIUM.get()
        };
    }

    private LootTable.Builder createRandomOreDrop(Item... possibleDrops) {
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ContextIntProviders.exactly(1));

        for (Item item : possibleDrops) {
            pool.add(
                    LootItem.lootTableItem(item)
                            .setWeight(1)
                            .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))
                            .apply(ApplyExplosionDecay.explosionDecay())
            );
        }

        return LootTable.lootTable().withPool(pool);
    }

    private LootTable.Builder dropShimmerDustUnlessSilkTouch(ItemLike silkTouchDrop) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(silkTouchDrop)
                        .when(hasSilkTouch())
                        .otherwise(LootItem.lootTableItem(ModItems.SHIMMER_DUST.get())
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(net.trique.chromacore.Constants.MOD_ID))
                .collect(Collectors.toList());
    }
}
