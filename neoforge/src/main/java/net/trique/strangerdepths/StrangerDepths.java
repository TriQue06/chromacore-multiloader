package net.trique.strangerdepths;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.trique.strangerdepths.datagen.ModDataGenerators;
import net.trique.strangerdepths.entity.YasharEyeEntity;
import net.trique.strangerdepths.event.ModEvents;
import net.trique.strangerdepths.platform.NeoForgeRegistryHelper;
import net.trique.strangerdepths.registry.ModEntities;

@Mod(Constants.MOD_ID)
public class StrangerDepths {

    public StrangerDepths(IEventBus eventBus) {
        StrangerDepthsCommon.init();
        StrangerDepthsCommon.registerTerraBlenderRegions();

        NeoForgeRegistryHelper.BLOCKS.register(eventBus);
        NeoForgeRegistryHelper.ITEMS.register(eventBus);
        NeoForgeRegistryHelper.CREATIVE_MODE_TABS.register(eventBus);
        NeoForgeRegistryHelper.FEATURE_TYPES.register(eventBus);
        NeoForgeRegistryHelper.MOB_EFFECTS.register(eventBus);
        NeoForgeRegistryHelper.ENTITY_TYPES.register(eventBus);
        NeoForgeRegistryHelper.SOUND_EVENTS.register(eventBus);

        eventBus.addListener((EntityAttributeCreationEvent event) ->
                event.put(ModEntities.YASHAR_EYE.get(), YasharEyeEntity.createAttributes().build()));
        eventBus.addListener((RegisterSpawnPlacementsEvent event) ->
                event.register(ModEntities.YASHAR_EYE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        YasharEyeEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        eventBus.addListener(ModDataGenerators::gatherRegistryEntries);
        eventBus.addListener(ModDataGenerators::gatherData);
        eventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(StrangerDepthsCommon::registerDispenserBehaviors));

        NeoForge.EVENT_BUS.addListener(StrangerDepths::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(StrangerDepths::onPlayerTick);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (ModEvents.onIncomingDamage(event.getEntity(), event.getSource(), event.getAmount())) {
            event.setAmount(0.0F);
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        ModEvents.onPlayerTick(event.getEntity());
    }
}
