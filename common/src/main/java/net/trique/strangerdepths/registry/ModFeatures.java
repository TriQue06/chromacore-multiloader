package net.trique.strangerdepths.registry;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.trique.strangerdepths.platform.Services;
import net.trique.strangerdepths.worldgen.GleamingVinesFeature;
import net.trique.strangerdepths.worldgen.LargeCelestineFeature;
import net.trique.strangerdepths.worldgen.LargeGravitiumFeature;
import net.trique.strangerdepths.worldgen.PurpleMushroomTreeFeature;
import net.trique.strangerdepths.worldgen.ScorchingVinesFeature;
import net.trique.strangerdepths.worldgen.YashariumOreFeature;

public class ModFeatures {

    public static final Supplier<MapCodec<LargeCelestineFeature>> LARGE_CELESTINE = Services.REGISTRY.registerFeatureType(
            "large_celestine", () -> LargeCelestineFeature.CODEC);

    public static final Supplier<MapCodec<GleamingVinesFeature>> GLEAMING_VINES = Services.REGISTRY.registerFeatureType(
            "gleaming_vines", () -> GleamingVinesFeature.CODEC);

    public static final Supplier<MapCodec<ScorchingVinesFeature>> SCORCHING_VINES = Services.REGISTRY.registerFeatureType(
            "scorching_vines", () -> ScorchingVinesFeature.CODEC);

    public static final Supplier<MapCodec<LargeGravitiumFeature>> LARGE_GRAVITIUM = Services.REGISTRY.registerFeatureType(
            "large_gravitium", () -> LargeGravitiumFeature.CODEC);

    public static final Supplier<MapCodec<PurpleMushroomTreeFeature>> PURPLE_MUSHROOM_TREE = Services.REGISTRY.registerFeatureType(
            "purple_mushroom_tree", () -> PurpleMushroomTreeFeature.CODEC);

    public static final Supplier<MapCodec<OreFeature>> YASHARIUM_ORE = Services.REGISTRY.registerFeatureType(
            "yasharium_ore", () -> YashariumOreFeature.CODEC);

    public static void init() {
    }
}
