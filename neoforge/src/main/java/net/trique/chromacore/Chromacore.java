package net.trique.chromacore;

import net.trique.chromacore.datagen.ModDataGenerators;
import net.trique.chromacore.platform.NeoForgeRegistryHelper;
import net.trique.chromacore.worldgen.ChromacoreSpawnRules;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.trique.chromacore.event.GemforgedEvents;

@Mod(Constants.MOD_ID)
public class Chromacore {

    public Chromacore(IEventBus eventBus) {

        CommonClass.init();
        CommonClass.registerTerraBlenderRegions();

        NeoForgeRegistryHelper.BLOCKS.register(eventBus);
        NeoForgeRegistryHelper.ITEMS.register(eventBus);
        NeoForgeRegistryHelper.CREATIVE_MODE_TABS.register(eventBus);
        NeoForgeRegistryHelper.FEATURE_TYPES.register(eventBus);
        NeoForgeRegistryHelper.MOB_EFFECTS.register(eventBus);
        NeoForgeRegistryHelper.PARTICLE_TYPES.register(eventBus);
        NeoForgeRegistryHelper.ENTITY_TYPES.register(eventBus);
        NeoForgeRegistryHelper.SOUND_EVENTS.register(eventBus);

        eventBus.addListener(ModDataGenerators::gatherRegistryEntries);
        eventBus.addListener(ModDataGenerators::gatherData);
        eventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(CommonClass::registerDispenserBehaviors));
        eventBus.addListener(Chromacore::registerSpawnPlacements);

        NeoForge.EVENT_BUS.addListener(Chromacore::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(Chromacore::onPlayerTick);

        Constants.LOG.info("Hello NeoForge world!");
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (GemforgedEvents.onIncomingDamage(event.getEntity(), event.getSource(), event.getAmount())) {
            event.setAmount(0.0F);
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        GemforgedEvents.onPlayerTick(event.getEntity());
    }

    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(EntityTypes.ALLAY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ChromacoreSpawnRules::checkAllaySpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
    }
}
