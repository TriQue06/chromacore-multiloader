package net.trique.chromacore.entity;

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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModMobEffects;
import net.trique.chromacore.registry.ModSounds;
import org.jspecify.annotations.Nullable;

/**
 * One phoenix sigil the Phoenix Wand spell sends from the wand to a friend: a small spinning phoenix circle and
 * flame cross, face forward, trailing fire. It first blooms at the wand's tip for {@link #HOLD_TICKS} ticks, then
 * flies to its target along a gentle arc (rising, then dropping onto them), easing in and out, always aimed at
 * where the target is now. When it reaches them they get Phoenix (see {@link PhoenixSpellEntity}) in a burst of
 * flame. If the target is gone it fizzles out.
 */
public class PhoenixBoltEntity extends Entity {

    /** Ticks the sigil blooms at the wand's tip before it flies. */
    public static final int HOLD_TICKS = 5;
    /** Average speed of the flight, blocks per tick. */
    private static final double SPEED = 0.8;
    private static final int MIN_FLIGHT = 8;
    /** The arc rises this much per block of distance, plus one block. */
    private static final double ARC = 0.3;

    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(PhoenixBoltEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> TARGET = SynchedEntityData.defineId(PhoenixBoltEntity.class, EntityDataSerializers.INT);

    private @Nullable Entity source;
    /** Server: where the flight starts and how many ticks it takes. */
    private Vec3 start = Vec3.ZERO;
    private int flightTicks = MIN_FLIGHT;

    public PhoenixBoltEntity(EntityType<? extends PhoenixBoltEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** Sends a sigil from {@code from} to {@code target}; {@code source} is who gives the effect. */
    public static PhoenixBoltEntity launch(ServerLevel level, Vec3 from, LivingEntity target, @Nullable Entity source) {
        PhoenixBoltEntity bolt = new PhoenixBoltEntity(ModEntities.PHOENIX_BOLT.get(), level);
        bolt.snapTo(from.x, from.y, from.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        bolt.entityData.set(START_TIME, level.getGameTime());
        bolt.entityData.set(TARGET, target.getId());
        bolt.source = source;
        bolt.start = from;
        bolt.flightTicks = Math.max(MIN_FLIGHT, Mth.ceil(from.distanceTo(aimPoint(target)) / SPEED));
        level.addFreshEntity(bolt);
        return bolt;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START_TIME, -1L);
        builder.define(TARGET, -1);
    }

    public float getBoltAge(float partialTicks) {
        long start = this.entityData.get(START_TIME);
        if (start < 0L) {
            return this.tickCount + partialTicks;
        }
        return (float) (this.level().getGameTime() - start) + partialTicks;
    }

    private @Nullable LivingEntity target() {
        return this.level().getEntity(this.entityData.get(TARGET)) instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    private static Vec3 aimPoint(LivingEntity target) {
        return target.position().add(0.0, target.getBbHeight() * 0.6, 0.0);
    }

    @Override
    public void tick() {
        Vec3 from = this.position();
        super.tick();
        if (this.level() instanceof ServerLevel server) {
            LivingEntity target = this.target();
            if (target == null) {
                server.sendParticles(ParticleTypes.SMOKE, from.x, from.y, from.z, 8, 0.15, 0.15, 0.15, 0.02);
                this.discard();
                return;
            }
            float age = this.getBoltAge(0.0F);
            if (age < HOLD_TICKS) {
                return;
            }
            Vec3 to = aimPoint(target);
            float p = Mth.clamp((age - HOLD_TICKS) / this.flightTicks, 0.0F, 1.0F);
            if (p >= 1.0F) {
                this.arrive(server, target, to);
                return;
            }
            // ease in and out along a quadratic arc through a point raised above the middle of the path
            double e = 0.5 - 0.5 * Math.cos(Math.PI * p);
            Vec3 control = this.start.lerp(to, 0.5).add(0.0, 1.0 + this.start.distanceTo(to) * ARC, 0.0);
            Vec3 a = this.start.lerp(control, e);
            Vec3 b = control.lerp(to, e);
            Vec3 next = a.lerp(b, e);
            this.setDeltaMovement(next.subtract(from));
            this.setPos(next);
        } else {
            this.trail(from);
        }
    }

    private void arrive(ServerLevel level, LivingEntity target, Vec3 at) {
        target.addEffect(new MobEffectInstance(ModMobEffects.holder(ModMobEffects.PHOENIX),
                PhoenixSpellTimeline.EFFECT_TICKS, 0, false, true, true), this.source);
        level.playSound(null, at.x, at.y, at.z, ModSounds.PHOENIX_SPELL_REBIRTH.get(), SoundSource.PLAYERS, 0.7F, 1.25F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8F, 1.4F);
        burst(level, target);
        this.discard();
    }

    /** A ring of flame round the target's feet and a column of embers up its body. */
    public static void burst(ServerLevel level, LivingEntity target) {
        RandomSource random = level.getRandom();
        double x = target.getX();
        double y = target.getY();
        double z = target.getZ();
        double w = Math.max(0.6, target.getBbWidth());
        for (int i = 0; i < 28; i++) {
            double a = i / 28.0 * Mth.TWO_PI;
            level.sendParticles(ParticleTypes.FLAME, x + Math.cos(a) * w, y + 0.1, z + Math.sin(a) * w, 0,
                    Math.cos(a), 0.15, Math.sin(a), 0.12);
        }
        for (int i = 0; i < 24; i++) {
            int color = PhoenixSpellEntity.PALETTE[2 + random.nextInt(PhoenixSpellEntity.PALETTE.length - 2)];
            level.sendParticles(new DustParticleOptions(color, 1.4F + random.nextFloat()),
                    x + (random.nextDouble() - 0.5) * w, y + random.nextDouble() * target.getBbHeight(),
                    z + (random.nextDouble() - 0.5) * w, 1, 0.0, 0.05, 0.0, 0.0);
        }
        level.sendParticles(ParticleTypes.LAVA, x, y + target.getBbHeight() * 0.5, z, 4, w * 0.3, 0.2, w * 0.3, 0.0);
    }

    /** Fire and phoenix dust left along the path flown this tick. */
    private void trail(Vec3 from) {
        Level level = this.level();
        RandomSource random = this.random;
        Vec3 to = this.position();
        for (int i = 0; i < 3; i++) {
            Vec3 p = from.lerp(to, random.nextDouble());
            level.addParticle(ParticleTypes.FLAME, p.x, p.y, p.z,
                    (random.nextDouble() - 0.5) * 0.04, (random.nextDouble() - 0.5) * 0.04, (random.nextDouble() - 0.5) * 0.04);
            int color = PhoenixSpellEntity.PALETTE[2 + random.nextInt(PhoenixSpellEntity.PALETTE.length - 2)];
            level.addParticle(new DustParticleOptions(color, 1.0F + random.nextFloat() * 0.6F), p.x, p.y, p.z, 0.0, 0.0, 0.0);
        }
        if (random.nextFloat() < 0.3F) {
            level.addParticle(ParticleTypes.SMALL_FLAME, to.x, to.y, to.z, 0.0, 0.02, 0.0);
        }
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
