package net.trique.strangerdepths.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.entity.CelestineBlastEntity;
import net.trique.strangerdepths.entity.CelestineFieldEntity;
import net.trique.strangerdepths.entity.CelestineOrbEntity;
import net.trique.strangerdepths.entity.CelestineShieldBurstEntity;
import net.trique.strangerdepths.entity.CelestineSpellEntity;
import net.trique.strangerdepths.entity.GhostArrowEntity;
import net.trique.strangerdepths.entity.GravitiumBurstEntity;
import net.trique.strangerdepths.entity.PhoenixAuraEntity;
import net.trique.strangerdepths.entity.PhoenixBoltEntity;
import net.trique.strangerdepths.entity.PhoenixOreBurstEntity;
import net.trique.strangerdepths.entity.PhoenixRebirthEntity;
import net.trique.strangerdepths.entity.PhoenixSpellEntity;
import net.trique.strangerdepths.entity.YasharEyeEntity;
import net.trique.strangerdepths.entity.YashariumSpellEntity;
import net.trique.strangerdepths.entity.YasharMesmerizeEntity;
import net.trique.strangerdepths.platform.Services;

public class ModEntities {

    public static final Supplier<EntityType<GhostArrowEntity>> GHOST_ARROW =
            Services.REGISTRY.registerEntityType("ghost_arrow", () ->
                    EntityType.Builder.<GhostArrowEntity>of(GhostArrowEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(key("ghost_arrow")));

    public static final Supplier<EntityType<YasharEyeEntity>> YASHAR_EYE =
            Services.REGISTRY.registerEntityType("yashar_eye", () ->
                    EntityType.Builder.of(YasharEyeEntity::new, MobCategory.AMBIENT)
                            .sized(1.5F, 1.5F)
                            .eyeHeight(0.75F)
                            .clientTrackingRange(5)
                            .build(key("yashar_eye")));

    public static final Supplier<EntityType<CelestineSpellEntity>> CELESTINE_SPELL =
            registerSpell("celestine_spell", CelestineSpellEntity::new, 0.5F, 0.1F, 8, 20);

    public static final Supplier<EntityType<YashariumSpellEntity>> YASHARIUM_SPELL =
            registerSpell("yasharium_spell", YashariumSpellEntity::new, 0.5F, 0.5F, 8, 20);

    public static final Supplier<EntityType<YasharMesmerizeEntity>> YASHAR_MESMERIZE =
            registerSpell("yashar_mesmerize", YasharMesmerizeEntity::new, 0.2F, 0.2F, 8, 1);

    public static final Supplier<EntityType<GravitiumBurstEntity>> GRAVITIUM_BURST =
            registerSpell("gravitium_burst", GravitiumBurstEntity::new, 0.5F, 0.5F, 8, 20);

    public static final Supplier<EntityType<PhoenixOreBurstEntity>> PHOENIX_ORE_BURST =
            registerSpell("phoenix_ore_burst", PhoenixOreBurstEntity::new, 0.5F, 0.5F, 8, 20);

    public static final Supplier<EntityType<PhoenixSpellEntity>> PHOENIX_SPELL =
            registerSpell("phoenix_spell", PhoenixSpellEntity::new, 0.5F, 0.1F, 8, 1);

    public static final Supplier<EntityType<PhoenixBoltEntity>> PHOENIX_BOLT =
            registerSpell("phoenix_bolt", PhoenixBoltEntity::new, 0.4F, 0.4F, 8, 1);

    public static final Supplier<EntityType<PhoenixAuraEntity>> PHOENIX_AURA =
            registerSpell("phoenix_aura", PhoenixAuraEntity::new, 0.2F, 0.2F, 8, 1);

    public static final Supplier<EntityType<PhoenixRebirthEntity>> PHOENIX_REBIRTH =
            registerSpell("phoenix_rebirth", PhoenixRebirthEntity::new, 0.5F, 0.5F, 8, 20);

    public static final Supplier<EntityType<CelestineOrbEntity>> CELESTINE_ORB =
            registerSpell("celestine_orb", CelestineOrbEntity::new, 0.5F, 0.5F, 10, 1);

    public static final Supplier<EntityType<CelestineBlastEntity>> CELESTINE_BLAST =
            registerSpell("celestine_blast", CelestineBlastEntity::new, 0.5F, 0.5F, 10, 20);

    public static final Supplier<EntityType<CelestineShieldBurstEntity>> CELESTINE_SHIELD_BURST =
            registerSpell("celestine_shield_burst", CelestineShieldBurstEntity::new, 0.5F, 0.5F, 10, 1);

    public static final Supplier<EntityType<CelestineFieldEntity>> CELESTINE_FIELD =
            registerSpell("celestine_field", CelestineFieldEntity::new, 0.5F, 0.5F, 10, 20);

    /**
     * A spell effect: nothing burns it and it drops nothing.
     *
     * @param trackingRange  how far away players still see it, in chunks
     * @param updateInterval ticks between position updates; 1 for effects that move
     */
    private static <T extends Entity> Supplier<EntityType<T>> registerSpell(String id, EntityType.EntityFactory<T> factory,
                                                                            float width, float height, int trackingRange, int updateInterval) {
        return Services.REGISTRY.registerEntityType(id, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .noLootTable()
                .sized(width, height)
                .fireImmune()
                .clientTrackingRange(trackingRange)
                .updateInterval(updateInterval)
                .build(key(id)));
    }

    private static ResourceKey<EntityType<?>> key(String id) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id));
    }

    public static void init() {
    }
}
