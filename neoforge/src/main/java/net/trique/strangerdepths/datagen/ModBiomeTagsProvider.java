package net.trique.strangerdepths.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.trique.strangerdepths.worldgen.ModBiomes;

public class ModBiomeTagsProvider extends BiomeTagsProvider {

    public ModBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(BiomeTags.IS_OVERWORLD).add(ModBiomes.SHIMMER_CAVES).add(ModBiomes.CELESTINE_CAVES).add(ModBiomes.SCORCHING_CAVES).add(ModBiomes.YASHAR_CAVES);
        tag(BiomeTags.IS_END).add(ModBiomes.GRAVITIUM_VALLEY);
        // it stands in for highlands/midlands, so End cities (and their elytra) keep spawning there
        tag(BiomeTags.HAS_END_CITY).add(ModBiomes.GRAVITIUM_VALLEY);
    }
}
