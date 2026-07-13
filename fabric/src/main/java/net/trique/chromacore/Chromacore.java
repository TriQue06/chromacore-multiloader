package net.trique.chromacore;

import net.trique.chromacore.worldgen.ChromacoreSpawnRules;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public class Chromacore implements ModInitializer {

    @Override
    public void onInitialize() {

        Constants.LOG.info("Hello Fabric world!");
        CommonClass.init();

        SpawnPlacements.register(EntityTypes.ALLAY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ChromacoreSpawnRules::checkAllaySpawnRules);

        CommonClass.registerDispenserBehaviors();
    }
}
