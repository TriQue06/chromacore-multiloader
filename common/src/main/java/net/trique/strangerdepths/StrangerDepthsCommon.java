package net.trique.strangerdepths;

import net.minecraft.core.dispenser.SpawnEggItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.trique.strangerdepths.registry.ModBlocks;
import net.trique.strangerdepths.registry.ModCreativeTabs;
import net.trique.strangerdepths.registry.ModEntities;
import net.trique.strangerdepths.registry.ModFeatures;
import net.trique.strangerdepths.registry.ModItems;
import net.trique.strangerdepths.registry.ModMobEffects;
import net.trique.strangerdepths.registry.ModSounds;
import net.trique.strangerdepths.worldgen.StrangerDepthsOverworldRegion;
import net.trique.strangerdepths.worldgen.ModBiomes;
import terrablender.api.EndBiomeRegistry;
import terrablender.api.MaterialRuleManager;
import terrablender.api.Regions;

/** Everything both loaders set up the same way; each loader's StrangerDepths class calls these. */
public final class StrangerDepthsCommon {

    private static final int GRAVITIUM_VALLEY_WEIGHT = 2;

    /** data/strangerdepths/worldgen/material_rule/overworld.json */
    private static final ResourceKey<MaterialRule> OVERWORLD_MATERIAL_RULE = ResourceKey.create(Registries.MATERIAL_RULE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "overworld"));

    private StrangerDepthsCommon() {
    }

    public static void init() {
        ModSounds.init();
        ModFeatures.init();
        ModMobEffects.init();
        ModBlocks.init();
        ModItems.init();
        ModEntities.init();
        ModCreativeTabs.init();
    }

    public static void registerDispenserBehaviors() {
        DispenserBlock.registerProjectileBehavior(ModItems.GHOST_ARROW.get());
        DispenserBlock.registerBehavior(ModItems.YASHAR_EYE_SPAWN_EGG.get(), new SpawnEggItemBehavior());
    }

    public static void registerTerraBlenderRegions() {
        Regions.register(new StrangerDepthsOverworldRegion());

        // Stone of the Stranger Depths cave biomes (lepidolite, scorchstone/blackstone, yasharite). TerraBlender
        // runs this rule only for biomes in the strangerdepths namespace and falls back to vanilla's rules
        // wherever it places nothing.
        MaterialRuleManager.addRules(MaterialRuleManager.RuleCategory.OVERWORLD, Constants.MOD_ID, OVERWORLD_MATERIAL_RULE);

        // Gravitium Valley takes both the island tops and their slopes; vanilla's pools weigh 10 each,
        // so weight 2 gives it about 1/6 of the outer End
        EndBiomeRegistry.registerHighlandsBiome(ModBiomes.GRAVITIUM_VALLEY, GRAVITIUM_VALLEY_WEIGHT);
        EndBiomeRegistry.registerMidlandsBiome(ModBiomes.GRAVITIUM_VALLEY, GRAVITIUM_VALLEY_WEIGHT);
    }
}
