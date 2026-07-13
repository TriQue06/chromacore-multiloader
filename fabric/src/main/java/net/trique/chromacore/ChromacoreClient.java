package net.trique.chromacore;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.particle.SonicBoomParticle;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModParticles;

public class ChromacoreClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ParticleProviderRegistry.getInstance().register(ModParticles.AZURE_BEAM.get(), SonicBoomParticle.Provider::new);
        EntityRendererRegistry.register(ModEntities.AMBER_CHARGE.get(), ThrownItemRenderer::new);
    }
}
