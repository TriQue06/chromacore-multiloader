package net.trique.strangerdepths.datagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.trique.strangerdepths.worldgen.ModBiomes;
import net.trique.strangerdepths.worldgen.ModConfiguredFeatures;
import net.trique.strangerdepths.worldgen.ModPlacedFeatures;

public class ModDataGenerators {

    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {

        event.add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
                .add(Registries.BIOME, ModBiomes::bootstrap)
                .lootTable(new LootTableProvider.SubProviderEntry(ModBlockLootSubProvider::new, LootContextParamSets.BLOCK))
                .lootTable(new LootTableProvider.SubProviderEntry(ModEntityLootSubProvider::new, LootContextParamSets.ENTITY))
                .recipe(ModRecipeProvider::new);
    }

    public static void gatherData(GatherDataEvent.Client event) {

        event.createProvider(ModBlockStateProvider::new);
        event.createProvider(ModBlockTagsProvider::new);
        event.createProvider(ModItemTagsProvider::new);
        event.createProvider(ModBiomeTagsProvider::new);
    }
}
