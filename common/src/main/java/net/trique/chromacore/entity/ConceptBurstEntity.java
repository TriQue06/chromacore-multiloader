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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * The Concept Weapon's burst: a yellow energy sphere that swells out of the caster in {@link #GROW_TICKS} ticks
 * to {@link #MAX_RADIUS} blocks, staying centred on them. Every entity the growing surface reaches, except the
 * caster, is hurled out of it once, very hard, and living ones take {@link #MAGIC_DAMAGE} magic plus
 * {@link #PHYSICAL_DAMAGE} physical damage. Then the sphere fades, leaving the golden version of the Celestine
 * Hammer blast's rune spell, the same size, spinning down where it burst. Drawn by ConceptBurstRenderer from the
 * synced start time.
 */
public class ConceptBurstEntity extends Entity {

    public static final float GROW_TICKS = 8.0F;
    public static final float FADE_TICKS = 7.0F;
    public static final float MAX_RADIUS = 8.0F;
    /** The golden rune spell (the Celestine Hammer blast's, in yellow) outlives the sphere, as the hammer's does. */
    public static final int LIFETIME = 40;

    public static final float MAGIC_DAMAGE = 2.0F;
    public static final float PHYSICAL_DAMAGE = 2.0F;
    /** Outward launch speed (blocks/tick), the same wherever the surface catches you: it is the wall that throws. */
    private static final double PUSH = 3.2;
    private static final double LIFT = 0.65;

    /** Yellow palette from the Concept Weapon texture, darkest to brightest. */
    public static final int[] PALETTE = {0x684E1E, 0xD48609, 0xE9B115, 0xFAD64A, 0xFDF55F, 0xFFFECF};

    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(ConceptBurstEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(ConceptBurstEntity.class, EntityDataSerializers.INT);

    /** Server: everything already thrown, so each entity is hit only once. */
    private final Set<Entity> hit = new HashSet<>();
    private boolean burstShown;

    public ConceptBurstEntity(EntityType<? extends ConceptBurstEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void cast(ServerLevel level, LivingEntity caster) {
        ConceptBurstEntity burst = new ConceptBurstEntity(ModEntities.CONCEPT_BURST.get(), level);
        Vec3 center = centerOf(caster);
        burst.snapTo(center.x, center.y, center.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        burst.entityData.set(START_TIME, level.getGameTime());
        burst.entityData.set(OWNER, caster.getId());
        level.addFreshEntity(burst);

        // a bright, rising whoomph: the celestine blast pitched up, a deep resonance under it and a beacon zing
        level.playSound(null, center.x, center.y, center.z, ModSounds.CONCEPT_WEAPON_BURST.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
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
        builder.define(OWNER, -1);
    }

    public float getBurstAge(float partialTicks) {
        long start = this.entityData.get(START_TIME);
        if (start < 0L) {
            return this.tickCount + partialTicks;
        }
        return (float) (this.level().getGameTime() - start) + partialTicks;
    }

    private @Nullable Entity owner() {
        return this.level().getEntity(this.entityData.get(OWNER));
    }

    @Override
    public void tick() {
        super.tick();
        Entity owner = this.owner();
        float age = this.getBurstAge(0.0F);
        // the sphere stays centred on its caster while it lives; the spell it leaves stays put
        if (owner != null && owner.isAlive() && age <= GROW_TICKS + FADE_TICKS) {
            Vec3 center = centerOf(owner);
            this.setPos(center.x, center.y, center.z);
        }
        if (this.level() instanceof ServerLevel server) {
            if (age <= GROW_TICKS + 1.0F) {
                this.sweep(server, owner, radius(age));
            }
            if (age >= LIFETIME) {
                this.discard();
            }
        } else if (!this.burstShown) {
            this.burstShown = true;
            this.burstParticles();
        }
    }

    /** Throws (and hurts) everything not yet hit that the surface of radius {@code r} has reached. */
    private void sweep(ServerLevel level, @Nullable Entity owner, float r) {
        Vec3 center = this.position();
        AABB area = new AABB(center, center).inflate(r);
        for (Entity target : level.getEntities(this, area, e -> this.canThrow(e, owner))) {
            AABB bb = target.getBoundingBox();
            double dx = Math.max(bb.minX - center.x, Math.max(0.0, center.x - bb.maxX));
            double dy = Math.max(bb.minY - center.y, Math.max(0.0, center.y - bb.maxY));
            double dz = Math.max(bb.minZ - center.z, Math.max(0.0, center.z - bb.maxZ));
            if (dx * dx + dy * dy + dz * dz > r * r || !this.hit.add(target)) {
                continue;
            }
            if (target instanceof LivingEntity living) {
                this.hurt(level, living, owner);
            }
            this.hurl(target, center);
        }
    }

    private boolean canThrow(Entity e, @Nullable Entity owner) {
        if (e == owner || !e.isAlive() || e.isSpectator() || e.noPhysics || e instanceof HangingEntity) {
            return false;
        }
        if (owner != null && (e.isPassengerOfSameVehicle(owner) || owner.hasPassenger(e))) {
            return false;
        }
        return !(e instanceof Player player && player.isCreative() && player.getAbilities().flying);
    }

    private void hurt(ServerLevel level, LivingEntity target, @Nullable Entity owner) {
        DamageSource magic = level.damageSources().indirectMagic(this, owner);
        DamageSource physical = owner instanceof Player player ? level.damageSources().playerAttack(player)
                : owner instanceof LivingEntity mob ? level.damageSources().mobAttack(mob)
                : level.damageSources().generic();
        target.hurtServer(level, magic, MAGIC_DAMAGE);
        // both halves land at once: without this the hurt cooldown from the first would swallow the second
        target.setInvulnerableTime(0);
        target.hurtServer(level, physical, PHYSICAL_DAMAGE);
    }

    private void hurl(Entity target, Vec3 center) {
        Vec3 offset = centerOf(target).subtract(center);
        Vec3 flat = new Vec3(offset.x, 0.0, offset.z);
        Vec3 dir = flat.lengthSqr() > 1.0E-4 ? flat.normalize()
                : Vec3.directionFromRotation(0.0F, this.random.nextFloat() * 360.0F);
        double resistance = target instanceof LivingEntity living
                ? Mth.clamp(living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0) : 0.0;
        double keep = 1.0 - resistance * 0.75;
        // above or below the caster you go up or down with it, never straight into the ground
        double vertical = Math.max(LIFT, offset.y > 0.0 ? offset.normalize().y * PUSH * 0.5 : LIFT);
        target.setDeltaMovement(dir.x * PUSH * keep, vertical * keep, dir.z * PUSH * keep);
        target.syncVelocity = true;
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
