package net.trique.strangerdepths;

import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.resources.Identifier;
import net.trique.strangerdepths.client.EntityLight;
import net.trique.strangerdepths.client.ModEntityRenderers;
import net.trique.strangerdepths.client.shimmer.ShimmerClientEffects;
import net.trique.strangerdepths.client.shimmer.ShimmerOverlay;
import net.trique.strangerdepths.client.ShimmerCapsuleRenderer;
import net.trique.strangerdepths.client.spell.CelestineFieldOverlay;
import net.trique.strangerdepths.client.spell.PhoenixAmbientSound;
import net.trique.strangerdepths.client.YasharGaze;
import net.trique.strangerdepths.client.YasharSight;
import net.trique.strangerdepths.client.YasharVisorRenderer;
import net.trique.strangerdepths.registry.ModItems;

public class StrangerDepthsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerAccessories();

        ModEntityRenderers.register(EntityRendererRegistry::register);
        ClientTickEvents.END_CLIENT_TICK.register(ShimmerClientEffects::tick);
        ClientTickEvents.END_CLIENT_TICK.register(PhoenixAmbientSound::tick);
        // The ore and Gravitium scans share the same rendering on both loaders.
        ClientTickEvents.END_CLIENT_TICK.register(client -> YasharSight.tick());
        ClientTickEvents.END_CLIENT_TICK.register(client -> YasharGaze.tick());
        ClientTickEvents.END_CLIENT_TICK.register(client -> EntityLight.tick());
        LevelRenderEvents.COLLECT_SUBMITS.register(context ->
                YasharSight.submit(context.levelState(), context.submitNodeCollector(), context.poseStack()));

        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_overlay"),
                (guiGraphics, deltaTracker) -> ShimmerOverlay.render(guiGraphics));
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "celestine_field_overlay"),
                (guiGraphics, deltaTracker) -> CelestineFieldOverlay.render(guiGraphics));
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "yashar_gaze"),
                (guiGraphics, deltaTracker) -> YasharGaze.render(guiGraphics));
    }

    /** The worn accessories: how they are drawn, and what tells {@link YasharSight} the visor is on. */
    private static void registerAccessories() {
        YasharSight.visorWorn = StrangerDepthsTrinkets::isVisorWorn;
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
