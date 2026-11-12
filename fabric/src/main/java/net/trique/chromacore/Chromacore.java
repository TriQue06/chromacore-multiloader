package net.trique.chromacore;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.minecraft.world.level.biome.Biomes;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.trique.chromacore.event.GemforgedEvents;
import net.trique.chromacore.worldgen.ChromacoreSpawnRules;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.trique.chromacore.worldgen.ModPlacedFeatures;

public class Chromacore implements ModInitializer {

    @Override
    public void onInitialize() {

        Constants.LOG.info("Hello Fabric world!");
        CommonClass.init();

        SpawnPlacements.register(EntityTypes.ALLAY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ChromacoreSpawnRules::checkAllaySpawnRules);

        CommonClass.registerDispenserBehaviors();

        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ModPlacedFeatures.RANDOM_GEM_VEIN_PLACED);
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.LUSH_CAVES), GenerationStep.Decoration.UNDERGROUND_ORES,
                ModPlacedFeatures.YASHARIUM_ORE);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !GemforgedEvents.onIncomingDamage(entity, source, amount));

        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(GemforgedEvents::onPlayerTick));
    }
}
