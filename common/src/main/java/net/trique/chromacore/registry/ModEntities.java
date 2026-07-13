package net.trique.chromacore.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.trique.chromacore.Constants;
import net.trique.chromacore.entity.AmberChargeEntity;
import net.trique.chromacore.platform.Services;

import java.util.function.Supplier;

public class ModEntities {

    public static final Supplier<EntityType<AmberChargeEntity>> AMBER_CHARGE =
            Services.REGISTRY.registerEntityType("amber_charge", () ->
                    EntityType.Builder.<AmberChargeEntity>of(AmberChargeEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                                    Identifier.fromNamespaceAndPath(Constants.MOD_ID, "amber_charge"))));

    public static void init() {
    }
}
