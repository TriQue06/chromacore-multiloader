package net.trique.chromacore.datagen;

import net.trique.chromacore.registry.ModDamageTypes;
import net.trique.chromacore.worldgen.ModBiomes;
import net.trique.chromacore.worldgen.ModConfiguredFeatures;
import net.trique.chromacore.worldgen.ModPlacedFeatures;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ModDataGenerators {

    public static void gatherData(GatherDataEvent.Client event) {

        event.createProvider(ModBlockStateProvider::new);
        event.createProvider(ModLootTableProvider::new);
        event.createProvider(ModRecipeProvider.Runner::new);
        event.createProvider(ModBlockTagsProvider::new);
        event.createProvider(ModItemTagsProvider::new);

        RegistrySetBuilder worldgenBuilder = new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, ModConfiguredFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
                .add(Registries.BIOME, ModBiomes::bootstrap)
                .add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap);

        event.createDatapackRegistryObjects(worldgenBuilder);

        event.createProvider(ModBiomeTagsProvider::new);
    }
}
