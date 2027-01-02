package net.trique.strangerdepths;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.trique.strangerdepths.entity.YasharEyeEntity;
import net.trique.strangerdepths.event.ModEvents;
import net.trique.strangerdepths.registry.ModEntities;

public class StrangerDepths implements ModInitializer {

    @Override
    public void onInitialize() {
        StrangerDepthsCommon.init();
        StrangerDepthsCommon.registerDispenserBehaviors();
        StrangerDepthsTrinkets.init();

        FabricDefaultAttributeRegistry.register(ModEntities.YASHAR_EYE.get(), YasharEyeEntity.createAttributes());
        SpawnPlacements.register(ModEntities.YASHAR_EYE.get(), SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, YasharEyeEntity::checkSpawnRules);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !ModEvents.onIncomingDamage(entity, source, amount));

        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(ModEvents::onPlayerTick));
    }
}
