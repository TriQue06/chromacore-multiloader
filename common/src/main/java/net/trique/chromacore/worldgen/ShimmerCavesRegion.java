package net.trique.chromacore.worldgen;

import net.trique.chromacore.Constants;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class ShimmerCavesRegion extends Region {

    private static final Climate.Parameter FULL_RANGE = Climate.Parameter.span(-1.0F, 1.0F);
    private static final Climate.Parameter DEPTH_UNDERGROUND = Climate.Parameter.span(0.2F, 0.9F);

    private static final Climate.ParameterPoint DRIPSTONE_CAVES_ORIGINAL = Climate.parameters(
            FULL_RANGE, FULL_RANGE, Climate.Parameter.span(0.8F, 1.0F), FULL_RANGE, DEPTH_UNDERGROUND, FULL_RANGE, 0.0F);

    // Average of the three original biomes' humidity/continentalness spans, so all three
    // cave biomes claim an equal share of climate-parameter space (equal rarity).
    // Widths kept identical across all three; centers kept distinct so no two biomes
    // end up with a fully identical 6-axis parameter point (which would make one unreachable).
    private static final Climate.Parameter EQUALIZED_HUMIDITY_LOW = Climate.Parameter.span(-0.4833F, 0.4833F);
    private static final Climate.Parameter EQUALIZED_HUMIDITY_HIGH = Climate.Parameter.span(0.0333F, 1.0F);
    private static final Climate.Parameter EQUALIZED_CONTINENTALNESS_SHIMMER = Climate.Parameter.span(0.1533F, 1.0F);
    private static final Climate.Parameter EQUALIZED_CONTINENTALNESS_AZURE = Climate.Parameter.span(-0.2233F, 0.6233F);
    private static final Climate.Parameter EQUALIZED_CONTINENTALNESS_AMBER = Climate.Parameter.span(-0.2433F, 0.6033F);

    private static final Climate.ParameterPoint DRIPSTONE_CAVES_MEDIUM = Climate.parameters(
            FULL_RANGE, EQUALIZED_HUMIDITY_LOW, EQUALIZED_CONTINENTALNESS_SHIMMER, Climate.Parameter.span(-0.6F, 1.0F),
            DEPTH_UNDERGROUND, Climate.Parameter.span(-1.0F, 0.3F), 0.0F);

    private static final Climate.ParameterPoint LUSH_CAVES_ORIGINAL = Climate.parameters(
            FULL_RANGE, Climate.Parameter.span(0.7F, 1.0F), FULL_RANGE, FULL_RANGE, DEPTH_UNDERGROUND, FULL_RANGE, 0.0F);

    private static final Climate.ParameterPoint LUSH_CAVES_MEDIUM = Climate.parameters(
            FULL_RANGE, EQUALIZED_HUMIDITY_HIGH, EQUALIZED_CONTINENTALNESS_AZURE, Climate.Parameter.span(-0.6F, 1.0F),
            DEPTH_UNDERGROUND, Climate.Parameter.span(-1.0F, 0.3F), 0.0F);

    private static final Climate.ParameterPoint SULFUR_CAVES_ORIGINAL = Climate.parameters(
            FULL_RANGE, FULL_RANGE, Climate.Parameter.span(-0.19F, 0.55F), Climate.Parameter.span(0.45F, 1.0F),
            DEPTH_UNDERGROUND, Climate.Parameter.span(-1.1F, -0.85F), 0.0F);

    private static final Climate.ParameterPoint AMBER_CAVES_MEDIUM = Climate.parameters(
            FULL_RANGE, EQUALIZED_HUMIDITY_LOW, EQUALIZED_CONTINENTALNESS_AMBER, Climate.Parameter.span(-0.6F, 1.0F),
            DEPTH_UNDERGROUND, Climate.Parameter.span(-1.0F, 0.3F), 0.0F);

    public ShimmerCavesRegion() {
        super(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_caves"), RegionType.OVERWORLD, 1);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        addModifiedVanillaOverworldBiomes(mapper, builder -> {
            builder.replaceParameter(DRIPSTONE_CAVES_ORIGINAL, DRIPSTONE_CAVES_MEDIUM);
            builder.replaceBiome(DRIPSTONE_CAVES_ORIGINAL, ModBiomes.SHIMMER_CAVES);

            builder.replaceParameter(LUSH_CAVES_ORIGINAL, LUSH_CAVES_MEDIUM);
            builder.replaceBiome(LUSH_CAVES_ORIGINAL, ModBiomes.AZURE_CAVES);

            builder.replaceParameter(SULFUR_CAVES_ORIGINAL, AMBER_CAVES_MEDIUM);
            builder.replaceBiome(SULFUR_CAVES_ORIGINAL, ModBiomes.AMBER_CAVES);
        });
    }
}
