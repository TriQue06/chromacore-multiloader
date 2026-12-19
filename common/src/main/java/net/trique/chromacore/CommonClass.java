package net.trique.chromacore;

import net.trique.chromacore.item.CelestineShardItem;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModCreativeTabs;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModFeatures;
import net.trique.chromacore.registry.ModItems;
import net.trique.chromacore.registry.ModMobEffects;
import net.trique.chromacore.registry.ModParticles;
import net.trique.chromacore.registry.ModSounds;
import net.trique.chromacore.worldgen.ModBiomes;
import net.trique.chromacore.worldgen.ChromacoreOverworldRegion;
import terrablender.api.EndBiomeRegistry;
import terrablender.api.MaterialRuleManager;
import terrablender.api.Regions;

public class CommonClass {

    public static void init() {

        ModSounds.init();
        ModFeatures.init();
        ModMobEffects.init();
        ModBlocks.init();
        ModItems.init();
        ModEntities.init();
        ModParticles.init();
        ModCreativeTabs.init();
    }

    /**
     * Dispenser davranislari, item registry'si dolduktan sonra cagrilmalidir
     * (Fabric: onInitialize sonunda, NeoForge: FMLCommonSetupEvent).
     */
    public static void registerDispenserBehaviors() {

        DispenserBlock.registerBehavior(ModItems.CELESTINE_SHARD.get(), new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack dispensed) {
                Direction facing = source.state().getValue(DispenserBlock.FACING);
                Vec3 origin = source.center().add(Vec3.atLowerCornerOf(facing.getUnitVec3i()).scale(0.7));
                CelestineShardItem.fireAzureBeam(source.level(), origin,
                        Vec3.atLowerCornerOf(facing.getUnitVec3i()), null);
                dispensed.shrink(1);
                return dispensed;
            }
        });
    }

    public static void registerTerraBlenderRegions() {
        Regions.register(new ChromacoreOverworldRegion());

        // Stone of the Chromacore cave biomes (lepidolite, scorchstone/blackstone, yasharite). TerraBlender
        // runs this rule only for biomes in the chromacore namespace and falls back to vanilla's rules
        // wherever it places nothing.
        MaterialRuleManager.addRules(MaterialRuleManager.RuleCategory.OVERWORLD, Constants.MOD_ID, OVERWORLD_MATERIAL_RULE);

        // Gravitium Valley takes both the island tops and their slopes; vanilla's pools weigh 10 each,
        // so weight 2 gives it about 1/6 of the outer End
        EndBiomeRegistry.registerHighlandsBiome(ModBiomes.GRAVITIUM_VALLEY, GRAVITIUM_VALLEY_WEIGHT);
        EndBiomeRegistry.registerMidlandsBiome(ModBiomes.GRAVITIUM_VALLEY, GRAVITIUM_VALLEY_WEIGHT);
    }

    private static final int GRAVITIUM_VALLEY_WEIGHT = 2;

    /** data/chromacore/worldgen/material_rule/overworld.json */
    private static final ResourceKey<MaterialRule> OVERWORLD_MATERIAL_RULE = ResourceKey.create(Registries.MATERIAL_RULE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "overworld"));
}
