package net.trique.strangerdepths.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.block.GravitiumClusterBlock;
import net.trique.strangerdepths.registry.ModEntities;

/**
 * The flat spell sprite a charged gravitium cluster leaves behind when it breaks. It grows
 * from a speck to 8 blocks across in 10 ticks (0.5 s), lying in the plane of the surface the cluster
 * grew from. The sprite itself is drawn by GravitiumBurstRenderer from the synced start time.
 *
 * It also carries out the burst's blinks on the server: everything caught by the burst
 * is teleported again {@link GravitiumClusterBlock#BLINK_INTERVAL} ticks after the previous blink.
 */
public class GravitiumBurstEntity extends SpellEntity {

    /** Darkest to brightest. */
    public static final int[] PALETTE = {0x28133F, 0x331E4C, 0x432862, 0x79549C, 0xC4A7DE, 0xF6E8FE};

    /** Ticks for the sprite to reach full size. */
    public static final float GROW_TICKS = 10.0F;
    /** Width of the sprite at full size, in blocks. */
    public static final float MAX_SIZE = 8.0F;
    private static final int LIFETIME = 13;

    private static final EntityDataAccessor<Integer> FACING = SynchedEntityData.defineId(GravitiumBurstEntity.class, EntityDataSerializers.INT);

    private boolean puffed;
    /** Server only: who the burst caught, and how many blinks they have had. */
    private final List<LivingEntity> blinkTargets = new ArrayList<>();
    private int blinksDone;

    public GravitiumBurstEntity(EntityType<? extends GravitiumBurstEntity> type, Level level) {
        super(type, level);
    }

    public static GravitiumBurstEntity spawn(ServerLevel level, Vec3 pos, Direction facing) {
        GravitiumBurstEntity burst = new GravitiumBurstEntity(ModEntities.GRAVITIUM_BURST.get(), level);
        burst.snapTo(pos.x, pos.y, pos.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        burst.startSpell();
        burst.entityData.set(FACING, facing.get3DDataValue());
        level.addFreshEntity(burst);
        return burst;
    }

    /** The entities to blink again; the caller has already done the first blink. */
    public void setBlinkTargets(List<LivingEntity> targets) {
        this.blinkTargets.clear();
        this.blinkTargets.addAll(targets);
        this.blinksDone = 1;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FACING, Direction.UP.get3DDataValue());
    }

    public Direction getFacing() {
        return Direction.from3DDataValue(this.entityData.get(FACING));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel server) {
            float age = this.getSpellAge(0.0F);
            while (!this.blinkTargets.isEmpty() && this.blinksDone < GravitiumClusterBlock.BLINKS
                    && age >= this.blinksDone * GravitiumClusterBlock.BLINK_INTERVAL) {
                this.blinksDone++;
                for (LivingEntity target : this.blinkTargets) {
                    GravitiumClusterBlock.blink(server, target, this.position());
                }
            }
            if (age >= LIFETIME) {
                this.discard();
            }
        } else if (!this.puffed) {
            this.puffed = true;
            this.puff();
        }
    }

    /** A handful of sparkles flung outwards along the sprite's plane. */
    private void puff() {
        Level level = this.level();
        RandomSource random = this.random;
        Direction facing = this.getFacing();
        for (int i = 0; i < 18; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double speed = 0.35 + random.nextDouble() * 0.45;
            double u = Math.cos(a) * speed;
            double v = Math.sin(a) * speed;
            Vec3 velocity = switch (facing.getAxis()) {
                case Y -> new Vec3(u, 0.0, v);
                case Z -> new Vec3(u, v, 0.0);
                case X -> new Vec3(0.0, u, v);
            };
            int color = brightColor(PALETTE, random);
            level.addParticle(new DustParticleOptions(color, 1.2F + random.nextFloat()), this.getX(), this.getY(), this.getZ(),
                    velocity.x, velocity.y, velocity.z);
        }
        for (int i = 0; i < 14; i++) {
            level.addParticle(ParticleTypes.PORTAL, this.getX(), this.getY(), this.getZ(),
                    (random.nextDouble() - 0.5) * 2.0, (random.nextDouble() - 0.5) * 2.0, (random.nextDouble() - 0.5) * 2.0);
        }
        for (int i = 0; i < 6; i++) {
            level.addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(),
                    (random.nextDouble() - 0.5) * 0.15, 0.02 + random.nextDouble() * 0.05, (random.nextDouble() - 0.5) * 0.15);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return distanceSqr < 96.0 * 96.0;
    }
}
