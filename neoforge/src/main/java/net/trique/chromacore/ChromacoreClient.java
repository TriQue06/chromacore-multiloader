package net.trique.chromacore;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.trique.chromacore.client.CurioAccessoryRenderer;
import net.trique.chromacore.client.ModEntityRenderers;
import net.trique.chromacore.client.shimmer.ShimmerClientEffects;
import net.trique.chromacore.client.shimmer.ShimmerOverlay;
import net.trique.chromacore.client.ShimmerCapsuleRenderer;
import net.trique.chromacore.client.spell.CelestineFieldOverlay;
import net.trique.chromacore.client.spell.PhoenixAmbientSound;
import net.trique.chromacore.client.YasharEyeLight;
import net.trique.chromacore.client.YasharGaze;
import net.trique.chromacore.client.YasharSight;
import net.trique.chromacore.client.YasharVisorRenderer;
import net.trique.chromacore.item.CurioYasharVisorItem;
import net.trique.chromacore.registry.ModItems;
import top.theillusivec4.curios.api.client.ICurioRenderer;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ChromacoreClient {

    public ChromacoreClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        YasharSight.visorWorn = CurioYasharVisorItem::isWorn;
    }

    @SubscribeEvent
    public static void registerAccessoryRenderers(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ICurioRenderer.register(ModItems.SHIMMER_CAPSULE.get(), () -> new CurioAccessoryRenderer(new ShimmerCapsuleRenderer()));
            ICurioRenderer.register(ModItems.YASHAR_VISOR.get(), () -> new CurioAccessoryRenderer(new YasharVisorRenderer()));
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ModEntityRenderers.register(event::registerEntityRenderer);
    }

    @SubscribeEvent
    public static void renderOverlays(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            CelestineFieldOverlay.render(event.getGuiGraphics());
            ShimmerOverlay.render(event.getGuiGraphics());
            YasharGaze.render(event.getGuiGraphics());
        }
    }

    @SubscribeEvent
    public static void submitLevelGeometry(SubmitCustomGeometryEvent event) {
        YasharSight.submit(event.getLevelRenderState(), event.getSubmitNodeCollector(), event.getPoseStack());
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        ShimmerClientEffects.tick(Minecraft.getInstance());
        PhoenixAmbientSound.tick(Minecraft.getInstance());
        YasharSight.tick();
        YasharGaze.tick();
        YasharEyeLight.tick();
    }
}
