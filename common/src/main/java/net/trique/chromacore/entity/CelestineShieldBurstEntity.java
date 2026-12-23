package net.trique.chromacore.entity;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;

import java.util.HashSet;
import java.util.Set;

/** A golden Celestine blast that sweeps outwards from a blocked hit. */
public class CelestineShieldBurstEntity extends Entity {

    public static final float GROW_TICKS = 8.0F;
    public static final float FADE_TICKS = 7.0F;
    public static final float MAX_RADIUS = (float) CelestineBlastEntity.RADIUS;
    /** The golden rune spell (the Celestine Hammer blast's, in yellow) outlives the sphere, as the hammer's does. */
    public static final int LIFETIME = 40;

    /** Golden shield-burst palette, darkest to brightest. */
    public static final int[] PALETTE = {0x684E1E, 0xD48609, 0xE9B115, 0xFAD64A, 0xFDF55F, 0xFFFECF};

    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(CelestineShieldBurstEntity.class, EntityDataSerializers.LONG);

    /** Server: everything already thrown, so each entity is hit only once. */
    private final Set<Entity> hit = new HashSet<>();
    private boolean burstShown;

    public CelestineShieldBurstEntity(EntityType<? extends CelestineShieldBurstEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void cast(ServerLevel level, LivingEntity caster) {
        CelestineShieldBurstEntity burst = new CelestineShieldBurstEntity(ModEntities.CELESTINE_SHIELD_BURST.get(), level);
        Vec3 center = centerOf(caster);
        burst.snapTo(center.x, center.y, center.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        burst.entityData.set(START_TIME, level.getGameTime());
        level.addFreshEntity(burst);

        // a bright, rising whoomph: the celestine blast pitched up, a deep resonance under it and a beacon zing
        level.playSound(null, center.x, center.y, center.z, ModSounds.CELESTINE_SHIELD_BURST_SOUND.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 2.0F, 0.6F);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.6F, 1.5F);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.4F, 0.7F);
    }

    private static Vec3 centerOf(Entity entity) {
        return entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
    }

    /** Radius at {@code age} ticks: a fast ease-out swell, then held while it fades. */
    public static float radius(float age) {
        float t = Mth.clamp(age / GROW_TICKS, 0.0F, 1.0F);
        float u = 1.0F - t;
        return MAX_RADIUS * (0.08F + 0.92F * (1.0F - u * u * u));
    }

    /** 1 while growing, then down to 0 over {@link #FADE_TICKS}. */
    public static float fade(float age) {
        return 1.0F - Mth.clamp((age - GROW_TICKS) / FADE_TICKS, 0.0F, 1.0F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START_TIME, -1L);
    }

    public float getBurstAge(float partialTicks) {
        long start = this.entityData.get(START_TIME);
        if (start < 0L) {
            return this.tickCount + partialTicks;
        }
        return (float) (this.level().getGameTime() - start) + partialTicks;
    }

    @Override
    public void tick() {
        super.tick();
        float age = this.getBurstAge(0.0F);
        if (this.level() instanceof ServerLevel server) {
            if (age <= GROW_TICKS + 1.0F) {
                this.sweep(server, radius(age));
            }
            if (age >= LIFETIME) {
                this.discard();
            }
        } else if (!this.burstShown) {
            this.burstShown = true;
            this.burstParticles();
        }
    }

    /** Throws everything not yet hit that the surface of radius {@code r} has reached. */
    private void sweep(ServerLevel level, float r) {
        Vec3 center = this.position();
        AABB area = new AABB(center, center).inflate(r);
        for (Entity target : level.getEntities(this, area, e -> e.isAlive() && !e.isSpectator() && !e.noPhysics)) {
            AABB bb = target.getBoundingBox();
            double dx = Math.max(bb.minX - center.x, Math.max(0.0, center.x - bb.maxX));
            double dy = Math.max(bb.minY - center.y, Math.max(0.0, center.y - bb.maxY));
            double dz = Math.max(bb.minZ - center.z, Math.max(0.0, center.z - bb.maxZ));
            if (dx * dx + dy * dy + dz * dz > r * r || !this.hit.add(target)) {
                continue;
            }
            CelestineBlastEntity.launchFromHammerBlast(target, centerOf(target).subtract(center));
        }
    }

    /** One spray of golden light and sparks from the caster the moment it bursts. */
    private void burstParticles() {
        Level level = this.level();
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        for (int i = 0; i < 60; i++) {
            Vec3 n = CelestineOrbEntity.randomUnit(random);
            double speed = 0.6 + random.nextDouble() * 0.6;
            int color = PALETTE[2 + random.nextInt(PALETTE.length - 2)];
            level.addParticle(new DustParticleOptions(color, 1.6F + random.nextFloat() * 1.2F), x, y, z,
                    n.x * speed, n.y * speed, n.z * speed);
        }
        for (int i = 0; i < 30; i++) {
            Vec3 n = CelestineOrbEntity.randomUnit(random);
            double speed = 0.5 + random.nextDouble() * 0.5;
            level.addParticle(ParticleTypes.END_ROD, x, y, z, n.x * speed, n.y * speed, n.z * speed);
        }
        for (int i = 0; i < 24; i++) {
            Vec3 n = CelestineOrbEntity.randomUnit(random);
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, x + n.x, y + n.y, z + n.z, n.x * 0.9, n.y * 0.9, n.z * 0.9);
        }
        level.addParticle(ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFAD64A), x, y, z, 0.0, 0.0, 0.0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return distanceSqr < 128.0 * 128.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
