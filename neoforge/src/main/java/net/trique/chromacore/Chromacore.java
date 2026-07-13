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
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@Mod(Constants.MOD_ID)
public class Chromacore {

    public Chromacore(IEventBus eventBus) {

        CommonClass.init();
        CommonClass.registerTerraBlenderRegions();

        NeoForgeRegistryHelper.BLOCKS.register(eventBus);
        NeoForgeRegistryHelper.ITEMS.register(eventBus);
        NeoForgeRegistryHelper.CREATIVE_MODE_TABS.register(eventBus);
        NeoForgeRegistryHelper.FEATURES.register(eventBus);
        NeoForgeRegistryHelper.MOB_EFFECTS.register(eventBus);
        NeoForgeRegistryHelper.PARTICLE_TYPES.register(eventBus);
        NeoForgeRegistryHelper.ENTITY_TYPES.register(eventBus);

        eventBus.addListener(ModDataGenerators::gatherData);
        eventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(CommonClass::registerDispenserBehaviors));
        eventBus.addListener(Chromacore::registerSpawnPlacements);

        Constants.LOG.info("Hello NeoForge world!");
    }

    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(EntityTypes.ALLAY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ChromacoreSpawnRules::checkAllaySpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
    }
}
