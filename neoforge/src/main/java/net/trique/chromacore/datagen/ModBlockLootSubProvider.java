package net.trique.chromacore.datagen;

import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModItems;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.EnchantmentPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.function.BiConsumer;

public class ModBlockLootSubProvider implements LootTableSubProvider {

    private final HolderLookup.Provider registries;

    public ModBlockLootSubProvider(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {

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
                ModBlocks.AMBER_BLOCK.get()
        );

        for (Block block : selfDropping) {
            output.accept(lootTableKey(block), dropSelf(block));
        }

        output.accept(lootTableKey(ModBlocks.LEPIDOLITE_SLAB.get()), dropSlab(ModBlocks.LEPIDOLITE_SLAB.get()));
        output.accept(lootTableKey(ModBlocks.POLISHED_LEPIDOLITE_SLAB.get()), dropSlab(ModBlocks.POLISHED_LEPIDOLITE_SLAB.get()));
        output.accept(lootTableKey(ModBlocks.LEPIDOLITE_BRICK_SLAB.get()), dropSlab(ModBlocks.LEPIDOLITE_BRICK_SLAB.get()));

        output.accept(lootTableKey(ModBlocks.SHIMMERBLOOM.get()), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM.get()));
        output.accept(lootTableKey(ModBlocks.SHIMMERBLOOM_FAN.get()), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM_FAN.get()));
        output.accept(lootTableKey(ModBlocks.SHIMMERBLOOM_WALL_FAN.get()), dropShimmerDustUnlessSilkTouch(ModBlocks.SHIMMERBLOOM_FAN.get()));

        output.accept(lootTableKey(ModBlocks.PURPLE_MUSHROOM_BLOCK.get()), dropHugeMushroomCap());
        output.accept(lootTableKey(ModBlocks.PURPLE_MUSHROOM_STEM.get()), dropOnlyWithSilkTouch(ModBlocks.PURPLE_MUSHROOM_STEM.get()));

        output.accept(lootTableKey(ModBlocks.SHIMMERING_VINES.get()), dropVineWithShearsOrFortune());
        output.accept(lootTableKey(ModBlocks.SHIMMERING_VINES_PLANT.get()), dropVineWithShearsOrFortune());

        output.accept(lootTableKey(ModBlocks.AMBER_CLUSTER.get()), dropAmberCluster());
    }

    private LootTable.Builder dropAmberCluster() {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(AlternativesEntry.alternatives(
                        LootItem.lootTableItem(ModBlocks.AMBER_CLUSTER.get()).when(hasSilkTouch()),
                        AlternativesEntry.alternatives(
                                LootItem.lootTableItem(ModItems.AMBER_SHARD.get())
                                        .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(registries.lookupOrThrow(Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES)))
                                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0f)))
                                        .apply(ApplyBonusCount.addOreBonusCount(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))),
                                LootItem.lootTableItem(ModItems.AMBER_SHARD.get())
                                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0f)))
                                        .apply(ApplyExplosionDecay.explosionDecay())))));
    }

    private LootTable.Builder dropVineWithShearsOrFortune() {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(LootItem.lootTableItem(ModBlocks.SHIMMERING_VINES.get())
                        .when(hasShearsOrSilkTouch())
                        .otherwise(LootItem.lootTableItem(ModBlocks.SHIMMERING_VINES.get())
                                .when(BonusLevelTableCondition.bonusLevelFlatChance(
                                        registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE),
                                        0.33f, 0.55f, 0.77f, 1.0f)))));
    }

    private LootItemCondition.Builder hasShearsOrSilkTouch() {
        return AnyOfCondition.anyOf(
                MatchTool.toolMatches(ItemPredicate.Builder.item().of(registries.lookupOrThrow(Registries.ITEM), Items.SHEARS)),
                hasSilkTouch());
    }

    private LootTable.Builder dropHugeMushroomCap() {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(LootItem.lootTableItem(ModBlocks.PURPLE_MUSHROOM_BLOCK.get())
                        .when(hasSilkTouch())
                        .otherwise(LootItem.lootTableItem(ModBlocks.PURPLE_MUSHROOM.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(-6.0f, 2.0f)))
                                .apply(LimitCount.limitCount(IntRange.lowerBound(0)))))
                .when(ExplosionCondition.survivesExplosion()));
    }

    private LootTable.Builder dropOnlyWithSilkTouch(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(LootItem.lootTableItem(block).when(hasSilkTouch()))
                .when(ExplosionCondition.survivesExplosion()));
    }

    private ResourceKey<LootTable> lootTableKey(Block block) {
        return block.getLootTable().orElseThrow();
    }

    private LootTable.Builder dropSelf(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(LootItem.lootTableItem(block))
                .when(ExplosionCondition.survivesExplosion()));
    }

    private LootTable.Builder dropSlab(Block slab) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(LootItem.lootTableItem(slab)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0f)))
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE))))
                .when(ExplosionCondition.survivesExplosion()));
    }

    private LootTable.Builder dropShimmerDustUnlessSilkTouch(Block silkTouchDrop) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(LootItem.lootTableItem(silkTouchDrop)
                        .when(hasSilkTouch())
                        .otherwise(LootItem.lootTableItem(ModItems.SHIMMER_DUST.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 3.0f))))));
    }

    private LootItemCondition.Builder hasSilkTouch() {
        return MatchTool.toolMatches(ItemPredicate.Builder.item()
                .withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(List.of(
                                new EnchantmentPredicate(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), MinMaxBounds.Ints.atLeast(1)))))
                        .build()));
    }
}
