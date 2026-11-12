package net.trique.chromacore.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;

/**
 * A short-lived "stage" for a burst of flat 2D shimmer glyphs. All glyph motion is computed on the
 * client from the entity id and its age (see ShimmerBurstRenderer), so one tiny entity drives
 * dozens of tumbling pixel-art sprites with no extra network traffic.
 */
public class ShimmerBurstEntity extends Entity {

    public enum Kind {
        ONSET(96, 26), BLAST(46, 10), GLITCH(30, 6), END(84, 16);

        public final int lifetime;
        public final int glyphs;

        Kind(int lifetime, int glyphs) {
            this.lifetime = lifetime;
            this.glyphs = glyphs;
        }

        static Kind byId(int id) {
            Kind[] values = values();
            return values[Mth.clamp(id, 0, values.length - 1)];
        }
    }

    /** Shimmer palette: mushroom purples/magenta + shimmerbloom periwinkle/blue-white. */
    public static final int[] PALETTE = {0x5A2984, 0x741BA7, 0xA023D0, 0xD05CE4, 0xBFB3EC, 0x749BEA, 0x66B0F5, 0xEDFBFB};

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(ShimmerBurstEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(ShimmerBurstEntity.class, EntityDataSerializers.LONG);

    public ShimmerBurstEntity(EntityType<? extends ShimmerBurstEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void spawn(ServerLevel level, Vec3 pos, Kind kind) {
        ShimmerBurstEntity burst = new ShimmerBurstEntity(ModEntities.SHIMMER_BURST.get(), level);
        burst.snapTo(pos.x, pos.y, pos.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        burst.entityData.set(KIND, kind.ordinal());
        burst.entityData.set(START_TIME, level.getGameTime());
        level.addFreshEntity(burst);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
        builder.define(START_TIME, -1L);
    }

    public Kind getKind() {
        return Kind.byId(this.entityData.get(KIND));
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
        if (this.level() instanceof ServerLevel server) {
            if (this.entityData.get(START_TIME) < 0L) {
                this.entityData.set(START_TIME, server.getGameTime());
            }
            if (this.getBurstAge(0.0F) >= this.getKind().lifetime) {
                this.discard();
            }
        } else {
            this.clientParticles((int) this.getBurstAge(0.0F));
        }
    }

    private DustParticleOptions dust(RandomSource random, float scale) {
        return new DustParticleOptions(PALETTE[random.nextInt(PALETTE.length)], scale);
    }

    private void clientParticles(int age) {
        Level level = this.level();
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        switch (this.getKind()) {
            case ONSET -> {
                if (age < 30) {
                    // a widening ring of dust on the ground, purple sparks shooting up
                    double r = 0.6 + age * 0.22;
                    for (int i = 0; i < 8; i++) {
                        double a = random.nextDouble() * Mth.TWO_PI;
                        level.addParticle(this.dust(random, 1.6F), x + Math.cos(a) * r, y + 0.15, z + Math.sin(a) * r, 0, 0, 0);
                    }
                    for (int i = 0; i < 4; i++) {
                        level.addParticle(ParticleTypes.REVERSE_PORTAL, x + (random.nextDouble() - 0.5) * 1.6,
                                y + random.nextDouble() * 2.0, z + (random.nextDouble() - 0.5) * 1.6, 0, 0.08, 0);
                    }
                }
            }
            case BLAST -> {
                if (age < 6) {
                    for (int i = 0; i < 10; i++) {
                        level.addParticle(this.dust(random, 2.0F), x + (random.nextDouble() - 0.5) * 3.0,
                                y + (random.nextDouble() - 0.5) * 3.0, z + (random.nextDouble() - 0.5) * 3.0, 0, 0, 0);
                    }
                    for (int i = 0; i < 5; i++) {
                        level.addParticle(ParticleTypes.WITCH, x, y, z, (random.nextDouble() - 0.5) * 0.6, random.nextDouble() * 0.4, (random.nextDouble() - 0.5) * 0.6);
                    }
                }
            }
            case GLITCH -> {
                if (age < 4) {
                    for (int i = 0; i < 6; i++) {
                        level.addParticle(ParticleTypes.REVERSE_PORTAL, x + (random.nextDouble() - 0.5) * 1.2,
                                y + (random.nextDouble() - 0.5) * 1.6, z + (random.nextDouble() - 0.5) * 1.2, 0, 0.05, 0);
                        level.addParticle(this.dust(random, 1.2F), x + (random.nextDouble() - 0.5) * 1.2,
                                y + (random.nextDouble() - 0.5) * 1.6, z + (random.nextDouble() - 0.5) * 1.2, 0, 0, 0);
                    }
                }
            }
            case END -> {
                if (age < 60) {
                    for (int i = 0; i < 3; i++) {
                        double a = random.nextDouble() * Mth.TWO_PI;
                        double r = random.nextDouble() * 2.5;
                        level.addParticle(new DustParticleOptions(PALETTE[4 + random.nextInt(4)], 1.0F),
                                x + Math.cos(a) * r, y + 0.2 + random.nextDouble() * 2.0, z + Math.sin(a) * r, 0, 0.3, 0);
                    }
                    if (age % 3 == 0) {
                        level.addParticle(ParticleTypes.END_ROD, x + (random.nextDouble() - 0.5) * 2.0, y + 1.0,
                                z + (random.nextDouble() - 0.5) * 2.0, 0, 0.02, 0);
                    }
                }
            }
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
        return distanceSqr < 96.0 * 96.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
