package net.trique.chromacore.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.trique.chromacore.Constants;
import net.trique.chromacore.entity.CelestineBlastEntity;
import net.trique.chromacore.entity.CelestineFieldEntity;
import net.trique.chromacore.entity.CelestineOrbEntity;
import net.trique.chromacore.entity.CelestineSpellEntity;
import net.trique.chromacore.entity.CelestineShieldBurstEntity;
import net.trique.chromacore.entity.PhoenixAuraEntity;
import net.trique.chromacore.entity.PhoenixRebirthEntity;
import net.trique.chromacore.entity.PhoenixOreBurstEntity;
import net.trique.chromacore.entity.PhoenixBoltEntity;
import net.trique.chromacore.entity.PhoenixSpellEntity;
import net.trique.chromacore.entity.GhostArrowEntity;
import net.trique.chromacore.entity.GravitiumBurstEntity;
import net.trique.chromacore.entity.YashariumSpellEntity;
import net.trique.chromacore.platform.Services;

import java.util.function.Supplier;

public class ModEntities {

    public static final Supplier<EntityType<GhostArrowEntity>> GHOST_ARROW =
            Services.REGISTRY.registerEntityType("ghost_arrow", () ->
                    EntityType.Builder.<GhostArrowEntity>of(GhostArrowEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(key("ghost_arrow")));

    public static final Supplier<EntityType<CelestineSpellEntity>> CELESTINE_SPELL =
            Services.REGISTRY.registerEntityType("celestine_spell", () ->
                    EntityType.Builder.<CelestineSpellEntity>of(CelestineSpellEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.1F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(20)
                            .build(key("celestine_spell")));

    public static final Supplier<EntityType<YashariumSpellEntity>> YASHARIUM_SPELL =
            Services.REGISTRY.registerEntityType("yasharium_spell", () ->
                    EntityType.Builder.<YashariumSpellEntity>of(YashariumSpellEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(20)
                            .build(key("yasharium_spell")));

    public static final Supplier<EntityType<GravitiumBurstEntity>> GRAVITIUM_BURST =
            Services.REGISTRY.registerEntityType("gravitium_burst", () ->
                    EntityType.Builder.<GravitiumBurstEntity>of(GravitiumBurstEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(20)
                            .build(key("gravitium_burst")));

    public static final Supplier<EntityType<PhoenixOreBurstEntity>> PHOENIX_ORE_BURST =
            Services.REGISTRY.registerEntityType("phoenix_ore_burst", () ->
                    EntityType.Builder.<PhoenixOreBurstEntity>of(PhoenixOreBurstEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(20)
                            .build(key("phoenix_ore_burst")));

    public static final Supplier<EntityType<PhoenixSpellEntity>> PHOENIX_SPELL =
            Services.REGISTRY.registerEntityType("phoenix_spell", () ->
                    EntityType.Builder.<PhoenixSpellEntity>of(PhoenixSpellEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.1F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            .build(key("phoenix_spell")));

    public static final Supplier<EntityType<PhoenixBoltEntity>> PHOENIX_BOLT =
            Services.REGISTRY.registerEntityType("phoenix_bolt", () ->
                    EntityType.Builder.<PhoenixBoltEntity>of(PhoenixBoltEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.4F, 0.4F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            .build(key("phoenix_bolt")));

    public static final Supplier<EntityType<PhoenixAuraEntity>> PHOENIX_AURA =
            Services.REGISTRY.registerEntityType("phoenix_aura", () ->
                    EntityType.Builder.<PhoenixAuraEntity>of(PhoenixAuraEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.2F, 0.2F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            .build(key("phoenix_aura")));

    public static final Supplier<EntityType<PhoenixRebirthEntity>> PHOENIX_REBIRTH =
            Services.REGISTRY.registerEntityType("phoenix_rebirth", () ->
                    EntityType.Builder.<PhoenixRebirthEntity>of(PhoenixRebirthEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .updateInterval(20)
                            .build(key("phoenix_rebirth")));

    public static final Supplier<EntityType<CelestineOrbEntity>> CELESTINE_ORB =
            Services.REGISTRY.registerEntityType("celestine_orb", () ->
                    EntityType.Builder.<CelestineOrbEntity>of(CelestineOrbEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(key("celestine_orb")));

    public static final Supplier<EntityType<CelestineBlastEntity>> CELESTINE_BLAST =
            Services.REGISTRY.registerEntityType("celestine_blast", () ->
                    EntityType.Builder.<CelestineBlastEntity>of(CelestineBlastEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(10)
                            .updateInterval(20)
                            .build(key("celestine_blast")));

    public static final Supplier<EntityType<CelestineShieldBurstEntity>> CELESTINE_SHIELD_BURST =
            Services.REGISTRY.registerEntityType("celestine_shield_burst", () ->
                    EntityType.Builder.<CelestineShieldBurstEntity>of(CelestineShieldBurstEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build(key("celestine_shield_burst")));

    public static final Supplier<EntityType<CelestineFieldEntity>> CELESTINE_FIELD =
            Services.REGISTRY.registerEntityType("celestine_field", () ->
                    EntityType.Builder.<CelestineFieldEntity>of(CelestineFieldEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .fireImmune()
                            .clientTrackingRange(10)
                            .updateInterval(20)
                            .build(key("celestine_field")));

    private static ResourceKey<EntityType<?>> key(String id) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }

    public static void init() {
    }
}
