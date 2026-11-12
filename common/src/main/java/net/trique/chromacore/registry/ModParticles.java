package net.trique.chromacore.registry;

import net.minecraft.core.particles.SimpleParticleType;
import net.trique.chromacore.platform.Services;

import java.util.function.Supplier;

public class ModParticles {

    public static final Supplier<SimpleParticleType> AZURE_BEAM =
            Services.REGISTRY.registerParticleType("azure_beam", () -> new SimpleParticleType(true) {});

    public static final Supplier<SimpleParticleType> PHOENIX_BEAM =
            Services.REGISTRY.registerParticleType("phoenix_beam", () -> new SimpleParticleType(true) {});

    public static void init() {
    }
}
