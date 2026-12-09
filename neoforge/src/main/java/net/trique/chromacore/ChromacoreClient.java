package net.trique.chromacore;

import net.minecraft.client.particle.SonicBoomParticle;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.trique.chromacore.client.GhostArrowEntityRenderer;
import net.trique.chromacore.client.spell.CelestineBlastRenderer;
import net.trique.chromacore.client.spell.CelestineFieldOverlay;
import net.trique.chromacore.client.spell.CelestineFieldRenderer;
import net.trique.chromacore.client.spell.CelestineOrbRenderer;
import net.trique.chromacore.client.spell.GravitiumBurstRenderer;
import net.trique.chromacore.client.spell.YashariumSpellRenderer;
import net.trique.chromacore.client.shimmer.ShimmerClientEffects;
import net.trique.chromacore.client.shimmer.ShimmerOverlay;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.trique.chromacore.client.spell.CelestineSpellRenderer;
import net.trique.chromacore.client.spell.PhoenixAmbientSound;
import net.trique.chromacore.client.spell.PhoenixAuraRenderer;
import net.trique.chromacore.client.spell.PhoenixRebirthRenderer;
import net.trique.chromacore.client.spell.PhoenixOreBurstRenderer;
import net.trique.chromacore.client.spell.PhoenixSpellRenderer;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModParticles;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ChromacoreClient {

    public ChromacoreClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void setupAccessories(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            top.theillusivec4.curios.api.client.ICurioRenderer.register(net.trique.chromacore.registry.ModItems.SHIMMER_CAPSULE.get(), () -> new net.trique.chromacore.client.ShimmerAccessoryRenderer());
            top.theillusivec4.curios.api.client.ICurioRenderer.register(net.trique.chromacore.registry.ModItems.YASHAR_VISOR.get(), () -> new net.trique.chromacore.client.YasharVisorRenderer());
        });
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.AZURE_BEAM.get(), SonicBoomParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GHOST_ARROW.get(), GhostArrowEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.CELESTINE_SPELL.get(), CelestineSpellRenderer::new);
        event.registerEntityRenderer(ModEntities.GRAVITIUM_BURST.get(), GravitiumBurstRenderer::new);
        event.registerEntityRenderer(ModEntities.CELESTINE_ORB.get(), CelestineOrbRenderer::new);
        event.registerEntityRenderer(ModEntities.CELESTINE_BLAST.get(), CelestineBlastRenderer::new);
        event.registerEntityRenderer(ModEntities.CONCEPT_BURST.get(), net.trique.chromacore.client.spell.ConceptBurstRenderer::new);
        event.registerEntityRenderer(ModEntities.CELESTINE_FIELD.get(), CelestineFieldRenderer::new);
        event.registerEntityRenderer(ModEntities.YASHARIUM_SPELL.get(), YashariumSpellRenderer::new);
        event.registerEntityRenderer(ModEntities.PHOENIX_SPELL.get(), PhoenixSpellRenderer::new);
        event.registerEntityRenderer(ModEntities.PHOENIX_BOLT.get(), net.trique.chromacore.client.spell.PhoenixBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.PHOENIX_ORE_BURST.get(), PhoenixOreBurstRenderer::new);
        event.registerEntityRenderer(ModEntities.PHOENIX_AURA.get(), PhoenixAuraRenderer::new);
        event.registerEntityRenderer(ModEntities.PHOENIX_REBIRTH.get(), PhoenixRebirthRenderer::new);
    }

    @SubscribeEvent
    public static void renderOverlays(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;
        CelestineFieldOverlay.render(event.getGuiGraphics());
        ShimmerOverlay.render(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        ShimmerClientEffects.tick(Minecraft.getInstance());
        PhoenixAmbientSound.tick(Minecraft.getInstance());
    }
}
