package net.trique.strangerdepths.datagen;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.registry.ModBlocks;
import net.trique.strangerdepths.registry.ModItems;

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
                ModBlocks.GRAVITIUM_BLOCK.get(),
                ModBlocks.PHOENIXTONE_BLOCK.get(),
                ModBlocks.YASHARIUM_BLOCK.get(),
                ModBlocks.SCORCHSTONE.get(),
                ModBlocks.SCORCHSTONE_STAIRS.get(),
                ModBlocks.SCORCHSTONE_WALL.get(),
                ModBlocks.SCORCHING_POPPY.get(),
                ModBlocks.YASHARITE.get(),
                ModBlocks.POLISHED_YASHARITE.get(),
                ModBlocks.YASHARITE_BRICKS.get(),
                ModBlocks.YASHARITE_STAIRS.get(),
                ModBlocks.YASHARITE_WALL.get(),
                ModBlocks.POLISHED_YASHARITE_STAIRS.get(),
                ModBlocks.POLISHED_YASHARITE_WALL.get(),
                ModBlocks.YASHARITE_BRICK_STAIRS.get(),
                ModBlocks.YASHARITE_BRICK_WALL.get()
        );

        for (Block block : selfDropping) {
            dropSelf(block);
        }

        List<Block> slabs = List.of(
                ModBlocks.LEPIDOLITE_SLAB.get(),
                ModBlocks.POLISHED_LEPIDOLITE_SLAB.get(),
                ModBlocks.LEPIDOLITE_BRICK_SLAB.get(),
                ModBlocks.SCORCHSTONE_SLAB.get(),
                ModBlocks.YASHARITE_SLAB.get(),
                ModBlocks.POLISHED_YASHARITE_SLAB.get(),
                ModBlocks.YASHARITE_BRICK_SLAB.get()
        );
        for (Block slab : slabs) {
            add(slab, this::createSlabItemTable);
        }

        // the sideways spike is the same item placed on a block's side
        dropOther(ModBlocks.WALL_CELESTINE_SPIKE.get(), ModItems.CELESTINE_SPIKE.get());

        add(ModBlocks.SHIMMERBLOOM.get(), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM.get()));
        add(ModBlocks.SHIMMERBLOOM_FAN.get(), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM_FAN.get()));
        add(ModBlocks.SHIMMERBLOOM_WALL_FAN.get(), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM_FAN.get()));

        add(ModBlocks.PURPLE_MUSHROOM_BLOCK.get(), block -> createMushroomBlockDrop(block, ModBlocks.PURPLE_MUSHROOM.get()));
        dropWhenSilkTouch(ModBlocks.PURPLE_MUSHROOM_STEM.get());

        addNetherVinesDropTable(ModBlocks.GLEAMING_VINES.get(), ModBlocks.GLEAMING_VINES_PLANT.get());
        addNetherVinesDropTable(ModBlocks.SCORCHING_VINES.get(), ModBlocks.SCORCHING_VINES_PLANT.get());
        add(ModBlocks.SCORCHING_SHRUB.get(), createShearsOnlyDrop(ModBlocks.SCORCHING_SHRUB.get()));

        // silk touch keeps the cluster; otherwise 2-4 gravitium
        add(ModBlocks.GRAVITIUM_CLUSTER.get(), block -> createSilkTouchDispatchTable(block,
                applyExplosionDecay(block, LootItem.lootTableItem(ModItems.GRAVITIUM.get())
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))));

        add(ModBlocks.YASHARIUM_LICHEN.get(), block -> createMultifaceBlockDrops(block, hasShears()));
        add(ModBlocks.YASHARIUM_ORE.get(), block -> createOreDrop(block, ModItems.YASHARIUM.get()));

        // silk touch keeps the ore; otherwise 2-4 phoenixtone (more with fortune)
        add(ModBlocks.PHOENIXTONE_ORE.get(), block -> createSilkTouchDispatchTable(block,
                applyExplosionDecay(block, LootItem.lootTableItem(ModItems.PHOENIXTONE.get())
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4)))
                        .apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE))))));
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
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Constants.MOD_ID))
                .collect(Collectors.toList());
    }
}
