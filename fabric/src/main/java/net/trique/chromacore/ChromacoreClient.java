package net.trique.chromacore;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.particle.SonicBoomParticle;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;
import net.trique.chromacore.client.GhostArrowEntityRenderer;
import net.trique.chromacore.client.shimmer.ShimmerBurstRenderer;
import net.trique.chromacore.client.spell.CelestineBlastRenderer;
import net.trique.chromacore.client.spell.CelestineFieldOverlay;
import net.trique.chromacore.client.spell.CelestineFieldRenderer;
import net.trique.chromacore.client.spell.CelestineOrbRenderer;
import net.trique.chromacore.client.spell.GravitiumBurstRenderer;
import net.trique.chromacore.client.spell.YashariumSpellRenderer;
import net.trique.chromacore.client.shimmer.ShimmerClientEffects;
import net.trique.chromacore.client.shimmer.ShimmerOverlay;
import net.trique.chromacore.client.spell.CelestineSpellRenderer;
import net.trique.chromacore.client.spell.PhoenixAmbientSound;
import net.trique.chromacore.client.spell.PhoenixAuraRenderer;
import net.trique.chromacore.client.spell.PhoenixRebirthRenderer;
import net.trique.chromacore.client.spell.PhoenixSpellRenderer;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModParticles;

public class ChromacoreClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ParticleProviderRegistry.getInstance().register(ModParticles.AZURE_BEAM.get(), SonicBoomParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ModParticles.PHOENIX_BEAM.get(), SonicBoomParticle.Provider::new);
        EntityRendererRegistry.register(ModEntities.THUNDER_PRISM.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.0F, false));
        EntityRendererRegistry.register(ModEntities.GHOST_ARROW.get(), GhostArrowEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_SPELL.get(), CelestineSpellRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHIMMER_BURST.get(), ShimmerBurstRenderer::new);
        EntityRendererRegistry.register(ModEntities.GRAVITIUM_BURST.get(), GravitiumBurstRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_ORB.get(), CelestineOrbRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_BLAST.get(), CelestineBlastRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_FIELD.get(), CelestineFieldRenderer::new);
        EntityRendererRegistry.register(ModEntities.YASHARIUM_SPELL.get(), YashariumSpellRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_SPELL.get(), PhoenixSpellRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_AURA.get(), PhoenixAuraRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_REBIRTH.get(), PhoenixRebirthRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(ShimmerClientEffects::tick);
        ClientTickEvents.END_CLIENT_TICK.register(PhoenixAmbientSound::tick);

        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_overlay"),
                (guiGraphics, deltaTracker) -> ShimmerOverlay.render(guiGraphics));
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "celestine_field_overlay"),
                (guiGraphics, deltaTracker) -> CelestineFieldOverlay.render(guiGraphics));
    }
}
