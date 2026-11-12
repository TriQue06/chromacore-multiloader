package net.trique.chromacore.registry;

import com.mojang.serialization.MapCodec;
import net.trique.chromacore.platform.Services;
import net.trique.chromacore.worldgen.LargeCelestineFeature;
import net.trique.chromacore.worldgen.LargeGravitiumFeature;
import net.trique.chromacore.worldgen.ScorchingVinesFeature;
import net.trique.chromacore.worldgen.ShimmeringVinesFeature;

import java.util.function.Supplier;

public class ModFeatures {

    public static final Supplier<MapCodec<LargeCelestineFeature>> LARGE_CELESTINE = Services.REGISTRY.registerFeatureType(
            "large_celestine", () -> LargeCelestineFeature.CODEC);

    public static final Supplier<MapCodec<ShimmeringVinesFeature>> SHIMMERING_VINES = Services.REGISTRY.registerFeatureType(
            "shimmering_vines", () -> ShimmeringVinesFeature.CODEC);

    public static final Supplier<MapCodec<ScorchingVinesFeature>> SCORCHING_VINES = Services.REGISTRY.registerFeatureType(
            "scorching_vines", () -> ScorchingVinesFeature.CODEC);

    public static final Supplier<MapCodec<LargeGravitiumFeature>> LARGE_GRAVITIUM = Services.REGISTRY.registerFeatureType(
            "large_gravitium", () -> LargeGravitiumFeature.CODEC);

    public static void init() {
    }
}
