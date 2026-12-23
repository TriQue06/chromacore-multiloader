package net.trique.chromacore;

import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;
import net.trique.chromacore.client.GhostArrowEntityRenderer;
import net.trique.chromacore.client.ShimmerCapsuleRenderer;
import net.trique.chromacore.client.YasharVisorRenderer;
import net.trique.chromacore.client.sight.YasharSight;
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
import net.trique.chromacore.client.spell.PhoenixOreBurstRenderer;
import net.trique.chromacore.client.spell.PhoenixSpellRenderer;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModItems;

public class ChromacoreClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerAccessories();

        EntityRendererRegistry.register(ModEntities.GHOST_ARROW.get(), GhostArrowEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_SPELL.get(), CelestineSpellRenderer::new);
        EntityRendererRegistry.register(ModEntities.GRAVITIUM_BURST.get(), GravitiumBurstRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_ORB.get(), CelestineOrbRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_BLAST.get(), CelestineBlastRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_SHIELD_BURST.get(), net.trique.chromacore.client.spell.CelestineShieldBurstRenderer::new);
        EntityRendererRegistry.register(ModEntities.CELESTINE_FIELD.get(), CelestineFieldRenderer::new);
        EntityRendererRegistry.register(ModEntities.YASHARIUM_SPELL.get(), YashariumSpellRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_SPELL.get(), PhoenixSpellRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_BOLT.get(), net.trique.chromacore.client.spell.PhoenixBoltRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_ORE_BURST.get(), PhoenixOreBurstRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_AURA.get(), PhoenixAuraRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHOENIX_REBIRTH.get(), PhoenixRebirthRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(ShimmerClientEffects::tick);
        ClientTickEvents.END_CLIENT_TICK.register(PhoenixAmbientSound::tick);
        // The ore and Gravitium scans share the same rendering on both loaders.
        ClientTickEvents.END_CLIENT_TICK.register(client -> YasharSight.tick());
        LevelRenderEvents.COLLECT_SUBMITS.register(context ->
                YasharSight.submit(context.levelState(), context.submitNodeCollector(), context.poseStack()));

        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_overlay"),
                (guiGraphics, deltaTracker) -> ShimmerOverlay.render(guiGraphics));
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "celestine_field_overlay"),
                (guiGraphics, deltaTracker) -> CelestineFieldOverlay.render(guiGraphics));
    }

    /** The worn accessories: how they are drawn, and what tells {@link YasharSight} the visor is on. */
    private static void registerAccessories() {
        YasharSight.visorWorn = ChromacoreTrinkets::isVisorWorn;
        TrinketRendererRegistry.registerRenderer(ModItems.SHIMMER_CAPSULE.get(), context -> {
            ShimmerCapsuleRenderer renderer = new ShimmerCapsuleRenderer();
            return (stack, slot, model, poses, collector, light, state, yaw, pitch) ->
                    renderer.submit(stack, model, poses, collector, light, state);
        });
        TrinketRendererRegistry.registerRenderer(ModItems.YASHAR_VISOR.get(), context -> {
            YasharVisorRenderer renderer = new YasharVisorRenderer();
            return (stack, slot, model, poses, collector, light, state, yaw, pitch) ->
                    renderer.submit(stack, model, poses, collector, light, state);
        });
    }
}
