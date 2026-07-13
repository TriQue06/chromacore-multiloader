package net.trique.chromacore.registry;

import net.trique.chromacore.platform.Services;
import net.trique.chromacore.worldgen.AmberBlobConfiguration;
import net.trique.chromacore.worldgen.AmberBlobFeature;
import net.trique.chromacore.worldgen.AmberClusterFeature;
import net.trique.chromacore.worldgen.LargeAmberFeature;
import net.trique.chromacore.worldgen.LargeCelestineFeature;
import net.trique.chromacore.worldgen.ShimmeringVinesFeature;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.function.Supplier;

public class ModFeatures {

    public static final Supplier<LargeCelestineFeature> LARGE_CELESTINE = Services.REGISTRY.registerFeature(
            "large_celestine", () -> new LargeCelestineFeature(LargeDripstoneConfiguration.CODEC));

    public static final Supplier<ShimmeringVinesFeature> SHIMMERING_VINES = Services.REGISTRY.registerFeature(
            "shimmering_vines", () -> new ShimmeringVinesFeature(NoneFeatureConfiguration.CODEC));

    public static final Supplier<LargeAmberFeature> LARGE_AMBER = Services.REGISTRY.registerFeature(
            "large_amber", () -> new LargeAmberFeature(LargeDripstoneConfiguration.CODEC));

    public static final Supplier<AmberClusterFeature> AMBER_CLUSTER = Services.REGISTRY.registerFeature(
            "amber_cluster", () -> new AmberClusterFeature(NoneFeatureConfiguration.CODEC));

    public static final Supplier<AmberBlobFeature> AMBER_BLOB = Services.REGISTRY.registerFeature(
            "amber_blob", () -> new AmberBlobFeature(AmberBlobConfiguration.CODEC));

    public static void init() {
    }
}
