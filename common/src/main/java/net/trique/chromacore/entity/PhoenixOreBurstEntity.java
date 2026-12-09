package net.trique.chromacore.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;

/**
 * The phoenix sigil a broken phoenixtone ore leaves behind: a horizontal phoenix circle that blooms
 * and bursts on exactly the yasharium ore's timing. At the burst everything alive around (the
 * player who mined it included) catches fire and is thrown back a little. The animation is computed on the client from the synced start time.
 */
public class PhoenixOreBurstEntity extends Entity {

    /** Same timing as the yasharium ore sigil (YashariumSpellEntity.Kind.ORE). */
    public static final int BUILD_TICKS = YashariumSpellEntity.Kind.ORE.buildTicks;
    public static final int BURST_TICKS = YashariumSpellEntity.Kind.ORE.burstTicks;

    private static final double REACH = 6.0;
    private static final float FIRE_SECONDS = 3.0F;
    private static final double PUSH = 0.8;
    private static final double LIFT = 0.35;

    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(PhoenixOreBurstEntity.class, EntityDataSerializers.LONG);

    private boolean burst;
    private boolean clientBurst;

    public PhoenixOreBurstEntity(EntityType<? extends PhoenixOreBurstEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void spawn(ServerLevel level, Vec3 center) {
        PhoenixOreBurstEntity burst = new PhoenixOreBurstEntity(ModEntities.PHOENIX_ORE_BURST.get(), level);
        burst.snapTo(center.x, center.y, center.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        burst.entityData.set(START_TIME, level.getGameTime());
        level.addFreshEntity(burst);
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
            if (!this.burst && age >= BUILD_TICKS) {
                this.burst = true;
                this.scorch(server);
                server.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.PHOENIX_SPELL_BLAZE.get(),
                        SoundSource.BLOCKS, 1.0F, 1.3F);
            }
            if (age >= BUILD_TICKS + BURST_TICKS) {
                this.discard();
            }
        } else if (!this.clientBurst && age >= BUILD_TICKS) {
            this.clientBurst = true;
            this.burstParticles();
        }
    }

    /** Sets everything alive around on fire (the miner too) and pushes it outwards. */
    private void scorch(ServerLevel level) {
        Vec3 center = this.position();
        AABB area = new AABB(center, center).inflate(REACH);
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand))) {
            Vec3 offset = mob.position().subtract(center);
            double dist = Math.sqrt(offset.x * offset.x + offset.z * offset.z);
            if (offset.length() > REACH) {
                continue;
            }
            mob.igniteForSeconds(FIRE_SECONDS);
            double falloff = 1.0 - Mth.clamp(offset.length() / REACH, 0.0, 1.0) * 0.5;
            double dx = dist > 1.0E-3 ? offset.x / dist : 0.0;
            double dz = dist > 1.0E-3 ? offset.z / dist : 0.0;
            mob.push(dx * PUSH * falloff, LIFT * falloff, dz * PUSH * falloff);
            // syncVelocity also reaches a player's own client, so the miner is pushed too
            mob.syncVelocity = true;
        }
    }

    private void particle(ParticleOptions options, double x, double y, double z, double dx, double dy, double dz) {
        this.level().addAlwaysVisibleParticle(options, true, x, y, z, dx, dy, dz);
    }

    private void burstParticles() {
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        int[] palette = PhoenixSpellEntity.PALETTE;
        for (int i = 0; i < 28; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double speed = 0.6 * (0.4 + random.nextDouble() * 0.6);
            int color = palette[2 + random.nextInt(palette.length - 2)];
            this.particle(new DustParticleOptions(color, 1.4F + random.nextFloat()), x, y, z, Math.cos(a) * speed, 0.05, Math.sin(a) * speed);
        }
        for (int i = 0; i < 24; i++) {
            double a = i / 24.0 * Mth.TWO_PI;
            this.particle(ParticleTypes.FLAME, x, y, z, Math.cos(a) * 0.45, 0.08, Math.sin(a) * 0.45);
        }
        for (int i = 0; i < 6; i++) {
            this.particle(ParticleTypes.LAVA, x, y, z, 0.0, 0.0, 0.0);
        }
        this.particle(ParticleTypes.EXPLOSION, x, y, z, 0.0, 0.0, 0.0);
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
