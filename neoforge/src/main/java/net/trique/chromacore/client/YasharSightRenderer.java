package net.trique.chromacore.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.trique.chromacore.Constants;
import net.trique.chromacore.client.sight.YasharSight;
import net.trique.chromacore.item.CurioYasharVisorItem;

/** NeoForge hooks for the shared {@link YasharSight} (the Fabric client calls the same two methods). */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class YasharSightRenderer {

    static {
        YasharSight.visorWorn = CurioYasharVisorItem::isWorn;
    }

    private YasharSightRenderer() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        YasharSight.tick();
    }

    @SubscribeEvent
    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        YasharSight.submit(event.getLevelRenderState(), event.getSubmitNodeCollector(), event.getPoseStack());
    }
}
