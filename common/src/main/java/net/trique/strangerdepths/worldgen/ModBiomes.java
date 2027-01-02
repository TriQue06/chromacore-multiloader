package net.trique.strangerdepths.worldgen;

import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.EndPlacements;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.registry.ModEntities;

public class ModBiomes {

    private static final int VANILLA_WATER_COLOR = 0x3F76E4;

    public static final ResourceKey<Biome> SHIMMER_CAVES = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_caves"));
    public static final ResourceKey<Biome> CELESTINE_CAVES = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "celestine_caves"));
    public static final ResourceKey<Biome> SCORCHING_CAVES = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "scorching_caves"));
    public static final ResourceKey<Biome> YASHAR_CAVES = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "yashar_caves"));
    public static final ResourceKey<Biome> GRAVITIUM_VALLEY = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "gravitium_valley"));

    public static void bootstrap(BootstrapContext<Biome> context) {

        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<WorldCarver> carvers = context.lookup(Registries.CARVER);

        bootstrapShimmerCaves(context, placedFeatures, carvers);
        bootstrapCelestineCaves(context, placedFeatures, carvers);
        bootstrapScorchingCaves(context, placedFeatures, carvers);
        bootstrapYasharCaves(context, placedFeatures, carvers);
        bootstrapGravitiumValley(context, placedFeatures, carvers);
    }

    private static void bootstrapShimmerCaves(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> placedFeatures, HolderGetter<WorldCarver> carvers) {

        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.dripstoneCavesSpawns(spawns);

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addSurfaceFreezing(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        BiomeDefaultFeatures.addPlainVegetation(generation);
        BiomeDefaultFeatures.addDefaultMushrooms(generation);
        BiomeDefaultFeatures.addDefaultExtraVegetation(generation, false);

        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_NORTH);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_SOUTH);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_EAST);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_WEST);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_UP);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.PURPLE_MUSHROOM);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.PURPLE_MUSHROOM_TREE);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_NEAR_MUSHROOM);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_STEM_NORTH);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_STEM_SOUTH);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_STEM_EAST);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SHIMMERBLOOM_FAN_STEM_WEST);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.SAND_BLOB);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.GLEAMING_VINES);

        Biome biome = new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8f)
                .downfall(0.4f)
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0xB878E0))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(9663707)
                        .foliageColorOverride(6966419)
                        .grassColorOverride(6966419)
                        .build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build())
                .build();

        context.register(SHIMMER_CAVES, biome);
    }

    private static void bootstrapCelestineCaves(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> placedFeatures, HolderGetter<WorldCarver> carvers) {

        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.dripstoneCavesSpawns(spawns);

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addSurfaceFreezing(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultOres(generation, true);
        BiomeDefaultFeatures.addDefaultSoftDisks(generation);
        BiomeDefaultFeatures.addPlainGrass(generation);
        BiomeDefaultFeatures.addPlainVegetation(generation);
        BiomeDefaultFeatures.addDefaultMushrooms(generation);
        BiomeDefaultFeatures.addDefaultExtraVegetation(generation, false);

        generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.LARGE_CELESTINE);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, ModPlacedFeatures.CELESTINE_CLUSTER);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.CALCITE_BLOB);

        Biome biome = new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8f)
                .downfall(0.4f)
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0x64ACE6))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(VANILLA_WATER_COLOR)
                        .build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build())
                .build();

        context.register(CELESTINE_CAVES, biome);
    }

    /**
     * Scorching Caves: scorchstone bands laid down exactly like lepidolite in the Shimmer Caves, and
     * blackstone everywhere else (data/strangerdepths/worldgen/material_rule/scorching_caves.json), so ordinary ores are rare. Big stone and deepslate blobs are put back into the blackstone first
     * (they are listed before the ores), then vanilla's own ore features fill them with stone and
     * deepslate ores as they would anywhere else. Glowing scorching vines, poppies and shrubs.
     */
    private static void bootstrapScorchingCaves(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> placedFeatures, HolderGetter<WorldCarver> carvers) {

        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.dripstoneCavesSpawns(spawns);

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);

        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.SCORCHING_STONE_BLOB);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.PHOENIXTONE_ORE);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.SCORCHING_DEEPSLATE_BLOB);
        BiomeDefaultFeatures.addDefaultOres(generation);

        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SCORCHING_VINES);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SCORCHING_POPPY);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SCORCHING_SHRUB);

        Biome biome = new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(2.0f)
                .downfall(0.0f)
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0xC2502A))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, List.of(
                        new AmbientParticle(ParticleTypes.ASH, 0.012F),
                        new AmbientParticle(new DustParticleOptions(0xF26A1F, 0.7F), 0.006F)))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(VANILLA_WATER_COLOR)
                        .foliageColorOverride(0xC9552A)
                        .grassColorOverride(0xC9552A)
                        .build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build())
                .build();

        context.register(SCORCHING_CAVES, biome);
    }

    private static void bootstrapYasharCaves(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> placedFeatures, HolderGetter<WorldCarver> carvers) {
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.dripstoneCavesSpawns(spawns);
        // three times as likely as bats; the eyes' own spawn rule keeps them apart
        spawns.addSpawn(ModEntities.YASHAR_EYE.get(), 30, ConstantInt.of(1));

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.YASHARIUM_ORE);

        context.register(YASHAR_CAVES, new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.7F)
                .specialEffects(new BiomeSpecialEffects.Builder().waterColor(VANILLA_WATER_COLOR).build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build())
                .build());
    }

    /**
     * Gravitium Valley: the End version of Mythic Chasms' Citrine Caves. End highlands terrain with
     * Large Gravitium formations on the island tops and
     * hanging from their undersides, and rarer extra-large ones. No chorus plants.
     * Placed by TerraBlender's End highlands/midlands pools (StrangerDepthsCommon.registerTerraBlenderRegions).
     */
    private static void bootstrapGravitiumValley(BootstrapContext<Biome> context, HolderGetter<PlacedFeature> placedFeatures, HolderGetter<WorldCarver> carvers) {

        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.endSpawns(spawns);

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
        generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.EXTRA_LARGE_GRAVITIUM);
        generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.EXTRA_LARGE_GRAVITIUM_HANGING);
        generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.LARGE_GRAVITIUM);
        generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.LARGE_GRAVITIUM_HANGING);

        Biome biome = new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.5f)
                .downfall(0.5f)
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, List.of(
                        new AmbientParticle(new DustParticleOptions(0x79549C, 0.8F), 0.004F),
                        new AmbientParticle(ParticleTypes.REVERSE_PORTAL, 0.003F)))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build())
                .build();

        context.register(GRAVITIUM_VALLEY, biome);
    }
}
