package net.trique.chromacore.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.trique.chromacore.Constants;

import org.jspecify.annotations.Nullable;

public class ModDamageTypes {

    public static final ResourceKey<DamageType> AZURE_BEAM = key("azure_beam");
    public static final ResourceKey<DamageType> AMBER_CHARGE = key("amber_charge");

    public static void bootstrap(BootstrapContext<DamageType> context) {
        context.register(AZURE_BEAM, new DamageType("chromacore.azure_beam", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        context.register(AMBER_CHARGE, new DamageType("chromacore.amber_charge", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> type, @Nullable Entity direct, @Nullable Entity causing) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type), direct, causing);
    }

    private static ResourceKey<DamageType> key(String id) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }
}
