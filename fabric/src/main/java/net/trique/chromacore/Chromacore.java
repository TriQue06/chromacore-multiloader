package net.trique.chromacore;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.trique.chromacore.event.GemforgedEvents;
import net.fabricmc.api.ModInitializer;

public class Chromacore implements ModInitializer {

    @Override
    public void onInitialize() {

        Constants.LOG.info("Hello Fabric world!");
        CommonClass.init();

        CommonClass.registerDispenserBehaviors();

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !GemforgedEvents.onIncomingDamage(entity, source, amount));

        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(GemforgedEvents::onPlayerTick));
    }
}
