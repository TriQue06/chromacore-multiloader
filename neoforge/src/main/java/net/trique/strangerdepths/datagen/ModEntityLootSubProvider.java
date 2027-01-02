package net.trique.strangerdepths.datagen;

import java.util.stream.Stream;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.trique.strangerdepths.registry.ModEntities;
import net.trique.strangerdepths.registry.ModItems;

/** What the mod's mobs drop. */
public class ModEntityLootSubProvider extends EntityLootSubProvider {

    public ModEntityLootSubProvider(LootTableSubProvider.Context context) {
        super(FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override
    public void generate() {
        this.add(ModEntities.YASHAR_EYE.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.YASHAR_EYE.get()))));
    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return Stream.of(ModEntities.YASHAR_EYE.get());
    }
}
