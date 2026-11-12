package net.trique.chromacore.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * The big translucent celestine sphere fired by the Celestine Hammer. The entity's position is the
 * sphere's centre. It flies straight at what the caster aimed at, barely pulled down by gravity, and
 * blows up ({@link CelestineBlastEntity}) when it touches a block or an entity, or on its own after
 * {@link #FUSE_TICKS} ticks. Movement is simulated identically on both sides, so it looks smooth.
 */
public class CelestineOrbEntity extends Entity {

    /** Visual radius of the sphere at full size, in blocks (about a 4x4x4 cube). */
    public static final float RADIUS = 2.0F;
    /** Ticks the sphere takes to swell from a small spark to full size right after the launch. */
    public static final float GROW_TICKS = 5.0F;
    public static final double SPEED = 1.6;
    private static final double GRAVITY = 0.005;
    /** Self-destructs after 2 seconds. */
    public static final int FUSE_TICKS = 40;
    /** Contact radius: a bit inside the visual surface, so it explodes as it visibly touches. */
    private static final double BLOCK_CONTACT = 1.3;
    private static final double ENTITY_CONTACT = 1.7;

    private @Nullable UUID ownerId;
    private int age;

    public CelestineOrbEntity(EntityType<? extends CelestineOrbEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void launch(ServerLevel level, LivingEntity caster) {
        CelestineOrbEntity orb = new CelestineOrbEntity(ModEntities.CELESTINE_ORB.get(), level);
        Vec3 look = caster.getLookAngle();
        Vec3 start = caster.getEyePosition().add(look.scale(1.6));
        orb.snapTo(start.x, start.y, start.z, caster.getYRot(), caster.getXRot());
        orb.setDeltaMovement(look.scale(SPEED));
        orb.ownerId = caster.getUUID();
        level.addFreshEntity(orb);
        level.playSound(null, orb, ModSounds.CELESTINE_ORB_FLY.get(), SoundSource.PLAYERS, 1.6F, 1.0F);
    }

    /** 0..1 swell right after the launch; the contact radii follow it. */
    public static float growth(float age) {
        float x = Mth.clamp(age / GROW_TICKS, 0.0F, 1.0F);
        float u = 1.0F - x;
        return 0.25F + 0.75F * (1.0F - u * u * u);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        this.age++;
        Vec3 from = this.position();
        Vec3 velocity = this.getDeltaMovement();
        Vec3 to = from.add(velocity);

        if (this.level() instanceof ServerLevel server) {
            Vec3 hit = this.findImpact(server, from, to);
            if (hit != null) {
                this.explode(server, hit);
                return;
            }
            if (this.age >= FUSE_TICKS) {
                this.explode(server, from);
                return;
            }
        } else {
            this.trailParticles(from, velocity);
        }

        this.setPos(to);
        this.setDeltaMovement(velocity.x, velocity.y - GRAVITY, velocity.z);
    }

    /** Where the sphere touches something on its way from {@code from} to {@code to}, or null. */
    private @Nullable Vec3 findImpact(ServerLevel level, Vec3 from, Vec3 to) {
        float grow = growth(this.age);
        double blockReach = BLOCK_CONTACT * grow;
        double entityReach = ENTITY_CONTACT * grow;
        Vec3 step = to.subtract(from);
        double length = step.length();
        Vec3 dir = length > 1.0E-6 ? step.scale(1.0 / length) : Vec3.ZERO;

        // the centre line first, so thin walls are never skipped
        BlockHitResult ray = level.clip(new ClipContext(from, to.add(dir.scale(blockReach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 rayStop = ray.getType() == HitResult.Type.MISS ? null : ray.getLocation().subtract(dir.scale(blockReach));

        Entity owner = this.ownerId != null ? level.getEntity(this.ownerId) : null;
        int subSteps = Math.max(1, Mth.ceil(length / 0.5));
        for (int i = 1; i <= subSteps; i++) {
            Vec3 p = from.add(step.scale((double) i / subSteps));
            if (rayStop != null && p.distanceToSqr(from) >= rayStop.distanceToSqr(from)) {
                return rayStop;
            }
            AABB box = new AABB(p, p).inflate(blockReach);
            if (!level.noBlockCollision(this, box)) {
                return p;
            }
            AABB reach = new AABB(p, p).inflate(entityReach);
            for (Entity e : level.getEntities(this, reach, e -> e != owner && e.isPickable() && !e.isSpectator() && e.isAlive())) {
                AABB bb = e.getBoundingBox();
                double dx = Math.max(bb.minX - p.x, Math.max(0.0, p.x - bb.maxX));
                double dy = Math.max(bb.minY - p.y, Math.max(0.0, p.y - bb.maxY));
                double dz = Math.max(bb.minZ - p.z, Math.max(0.0, p.z - bb.maxZ));
                if (dx * dx + dy * dy + dz * dz <= entityReach * entityReach) {
                    return p;
                }
            }
        }
        return rayStop;
    }

    private void explode(ServerLevel level, Vec3 at) {
        Entity owner = this.ownerId != null ? level.getEntity(this.ownerId) : null;
        CelestineBlastEntity.detonate(level, at, owner);
        this.discard();
    }

    /** Celestine dust and sparkles streaming off the sphere's surface and trailing behind it. */
    private void trailParticles(Vec3 center, Vec3 velocity) {
        Level level = this.level();
        RandomSource random = this.random;
        float r = RADIUS * growth(this.age);
        for (int i = 0; i < 4; i++) {
            Vec3 n = randomUnit(random);
            Vec3 p = center.add(n.scale(r * 0.95));
            int color = CelestineSpellEntity.PALETTE[2 + random.nextInt(CelestineSpellEntity.PALETTE.length - 2)];
            level.addParticle(new DustParticleOptions(color, 1.4F + random.nextFloat()), p.x, p.y, p.z, 0.0, 0.0, 0.0);
        }
        for (int i = 0; i < 2; i++) {
            Vec3 n = randomUnit(random);
            Vec3 p = center.add(n.scale(r * 0.8));
            level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z,
                    n.x * 0.05 - velocity.x * 0.08, n.y * 0.05 - velocity.y * 0.08, n.z * 0.05 - velocity.z * 0.08);
        }
        if (this.age % 2 == 0) {
            Vec3 n = randomUnit(random);
            Vec3 p = center.add(n.scale(r * 0.6));
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, n.x * 0.2, n.y * 0.2, n.z * 0.2);
        }
    }

    static Vec3 randomUnit(RandomSource random) {
        double y = random.nextDouble() * 2.0 - 1.0;
        double a = random.nextDouble() * Mth.TWO_PI;
        double s = Math.sqrt(1.0 - y * y);
        return new Vec3(Math.cos(a) * s, y, Math.sin(a) * s);
    }

    public int getAge() {
        return this.age;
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
        return distanceSqr < 160.0 * 160.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.ownerId = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.age = input.getIntOr("Age", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (this.ownerId != null) {
            output.store("Owner", UUIDUtil.CODEC, this.ownerId);
        }
        output.putInt("Age", this.age);
    }
}
