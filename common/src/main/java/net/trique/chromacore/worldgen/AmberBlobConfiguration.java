package net.trique.chromacore.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record AmberBlobConfiguration(int radius, int tries) implements FeatureConfiguration {

    public static final Codec<AmberBlobConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 16).fieldOf("radius").forGetter(AmberBlobConfiguration::radius),
            Codec.intRange(1, 4000).fieldOf("tries").forGetter(AmberBlobConfiguration::tries)
    ).apply(instance, AmberBlobConfiguration::new));
}
