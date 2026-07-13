package net.trique.chromacore;

import net.minecraft.client.particle.SonicBoomParticle;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModParticles;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ChromacoreClient {

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.AZURE_BEAM.get(), SonicBoomParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.AMBER_CHARGE.get(), ThrownItemRenderer::new);
    }
}
