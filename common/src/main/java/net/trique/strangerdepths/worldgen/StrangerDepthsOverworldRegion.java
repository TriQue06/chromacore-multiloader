package net.trique.strangerdepths.worldgen;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.trique.strangerdepths.Constants;
import terrablender.api.Region;
import terrablender.api.RegionType;

/**
 * Stranger Depths' overworld region: the complete, unmodified vanilla overworld layout plus Stranger Depths'
 * four cave biomes as extra underground pockets. No vanilla biome is replaced or moved, so dripstone,
 * lush, sulfur caves and the deep dark generate here exactly as they do in the vanilla region.
 *
 * <p>Where vanilla's cave biomes sit (26.3 OverworldBiomeBuilder), each at depth 0.2..0.9:
 * <ul>
 *   <li>dripstone caves: continentalness 0.8..1</li>
 *   <li>lush caves: humidity 0.7..1</li>
 *   <li>sulfur caves: continentalness -0.19..0.55, erosion 0.45..1, weirdness -1.1..-0.85</li>
 *   <li>deep dark: depth 1.1 (bottom biome), erosion -1..-0.375</li>
 * </ul>
 * Everywhere else underground is the surface biome carried down. Stranger Depths' caves claim parts of
 * that ordinary underground only: inland (continentalness -0.11..0.75, so never under oceans and never
 * reaching dripstone), humidity below lush caves' 0.7, weirdness above sulfur caves' -0.85. Within that,
 * each biome takes its own temperature/humidity patch, matching its theme, and the patches never
 * touch each other, so all of them and every vanilla biome stay reachable. Measured in vanilla's own
 * climate bands (which are each about equally common) every patch covers roughly the same share,
 * about 5-7% of that ordinary underground, i.e. scattered pockets rather than a takeover.
 * <ul>
 *   <li>Celestine Caves (icy): cold and dry, temperature -1..-0.45, humidity -1..-0.25</li>
 *   <li>Shimmer Caves: cool and moderate, temperature -0.45..-0.15, humidity 0..0.4</li>
 *   <li>Yashar Caves (lush green): warm and humid, temperature 0.05..0.55, humidity 0.2..0.69,
 *       next to where lush caves begin</li>
 *   <li>Scorching Caves: hot and dry, temperature 0.55..1, humidity -1..-0.25</li>
 * </ul>
 */
public class StrangerDepthsOverworldRegion extends Region {

    /**
     * Region weight. Vanilla's own region weighs 10 by default (TerraBlender config). As this region is
     * the vanilla layout plus extra cave pockets, a high weight removes nothing; it only decides in how
     * much of the world the Stranger Depths caves can appear.
     */
    public static final int WEIGHT = 6;

    private static final Climate.Parameter DEPTH_UNDERGROUND = Climate.Parameter.span(0.2F, 0.9F);
    /** Inland only: not under oceans or coasts, and below dripstone caves' 0.8. */
    private static final Climate.Parameter CONTINENTALNESS = Climate.Parameter.span(-0.11F, 0.75F);
    private static final Climate.Parameter EROSION = Climate.Parameter.span(-1.0F, 1.0F);
    /** Above sulfur caves' weirdness (-1.1..-0.85). */
    private static final Climate.Parameter WEIRDNESS = Climate.Parameter.span(-0.8F, 1.0F);

    private static final Climate.ParameterPoint CELESTINE_CAVES = cave(-1.0F, -0.45F, -1.0F, -0.25F);
    private static final Climate.ParameterPoint SHIMMER_CAVES = cave(-0.45F, -0.15F, 0.0F, 0.4F);
    private static final Climate.ParameterPoint YASHAR_CAVES = cave(0.05F, 0.55F, 0.2F, 0.69F);
    private static final Climate.ParameterPoint SCORCHING_CAVES = cave(0.55F, 1.0F, -1.0F, -0.25F);

    public StrangerDepthsOverworldRegion() {
        super(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "overworld"), RegionType.OVERWORLD, WEIGHT);
    }

    private static Climate.ParameterPoint cave(float minTemperature, float maxTemperature, float minHumidity, float maxHumidity) {
        return Climate.parameters(
                Climate.Parameter.span(minTemperature, maxTemperature),
                Climate.Parameter.span(minHumidity, maxHumidity),
                CONTINENTALNESS, EROSION, DEPTH_UNDERGROUND, WEIRDNESS, 0.0F);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        // the whole vanilla overworld, untouched
        addModifiedVanillaOverworldBiomes(mapper, builder -> {});

        addBiome(mapper, CELESTINE_CAVES, ModBiomes.CELESTINE_CAVES);
        addBiome(mapper, SHIMMER_CAVES, ModBiomes.SHIMMER_CAVES);
        addBiome(mapper, YASHAR_CAVES, ModBiomes.YASHAR_CAVES);
        addBiome(mapper, SCORCHING_CAVES, ModBiomes.SCORCHING_CAVES);
    }
}
