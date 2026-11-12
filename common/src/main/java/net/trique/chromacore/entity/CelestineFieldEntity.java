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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * The Celestine Wand's field: a celestine sphere centred on the caster that swells from a speck to
 * 32 blocks across over the whole spell animation (reaching full size as the spell ends), stays at
 * full size for 8 more seconds, then bursts in a huge celestine blast that throws everything
 * outwards. Its effects always follow its current size. Players inside see the world tinted blue.
 *
 * <ul>
 *   <li><b>Inside</b> there is no gravity and no air drag: whatever moves keeps going at the same
 *       speed (jump and you rise steadily until you leave the sphere).</li>
 *   <li><b>Crossing in</b> from outside slingshots: the entity is pulled to the centre in 0.1 s,
 *       spins there for 0.5 s and is hurled through to the exact opposite side in 0.1 s, out of the
 *       sphere. Being swallowed by the growing sphere does not count as crossing in.</li>
 * </ul>
 *
 * Players move on their own client, so the drag-free motion of the local player is done there
 * (no gravity is a synced flag set by the server); everything else happens on the server.
 */
public class CelestineFieldEntity extends Entity {

    /** Full radius: a 32x32x32 sphere. */
    public static final float MAX_RADIUS = 16.0F;
    public static final float START_RADIUS = 0.15F;
    /** Ticks to swell to full size: the length of the spell animation. */
    public static final float GROW_TICKS = CelestineSpellTimeline.END;
    /** Ticks it then stays at full size: 8 seconds. */
    public static final int HOLD_TICKS = 160;
    public static final int BURST_TICK = (int) GROW_TICKS + HOLD_TICKS;
    /** The sphere's own burst animation after that. */
    public static final int BURST_ANIM_TICKS = 6;

    /**
     * Slingshot phases, in ticks: swept in to the centre, circling there, swept out through the
     * other side. In and out are eased (fast start, soft arrival) so they read as one fast rush.
     */
    private static final double[] SLING_IN = {0.5, 0.85, 1.0};
    private static final int SLING_SPIN = 10;
    private static final double[] SLING_OUT = {0.3, 0.7, 1.0};
    /** Little circle the entity whirls around the centre on, and how fast. */
    private static final double SPIN_RADIUS = 0.8;
    private static final double SPIN_RATE = 0.65;
    private static final float SPIN_BODY_DEG = 36.0F;
    private static final double SLING_EXIT_SPEED = 1.4;
    /** After being hurled out, an entity cannot be slingshot again for this long. */
    private static final int SLING_IMMUNITY = 30;

    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(CelestineFieldEntity.class, EntityDataSerializers.LONG);

    /**
     * Body-centre distance of every nearby entity last tick, and the radius then. On the server this
     * covers everything but players; on a client only its own player (players move on their client).
     */
    private final Map<Integer, Double> lastDistance = new HashMap<>();
    private float lastRadius = START_RADIUS;
    /** Server: entities whose gravity this field turned off. */
    private final Set<LivingEntity> weightless = new HashSet<>();
    /** Last velocity of entities drifting inside, to undo air drag. */
    private final Map<Integer, Vec3> drift = new HashMap<>();
    private final Map<Integer, Sling> slings = new HashMap<>();
    private final Map<Integer, Long> immuneUntil = new HashMap<>();
    private boolean burst;

    private static final class Sling {
        final LivingEntity entity;
        final Vec3 start;
        final Vec3 dir;
        final int startTick;
        @Nullable Vec3 exit;

        Sling(LivingEntity entity, Vec3 start, Vec3 dir, int startTick) {
            this.entity = entity;
            this.start = start;
            this.dir = dir;
            this.startTick = startTick;
        }
    }

    public CelestineFieldEntity(EntityType<? extends CelestineFieldEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void create(ServerLevel level, LivingEntity caster) {
        CelestineFieldEntity field = new CelestineFieldEntity(ModEntities.CELESTINE_FIELD.get(), level);
        field.snapTo(caster.getX(), caster.getY() + caster.getBbHeight() * 0.5, caster.getZ(), level.getRandom().nextFloat() * 360.0F, 0.0F);
        field.entityData.set(START_TIME, level.getGameTime());
        level.addFreshEntity(field);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START_TIME, -1L);
    }

    public float getFieldAge(float partialTicks) {
        long start = this.entityData.get(START_TIME);
        if (start < 0L) {
            return this.tickCount + partialTicks;
        }
        return (float) (this.level().getGameTime() - start) + partialTicks;
    }

    /** Radius of the sphere (and of its effects) at a given age. */
    public static float radius(float age) {
        float x = Mth.clamp(age / GROW_TICKS, 0.0F, 1.0F);
        float u = 1.0F - x;
        return START_RADIUS + (MAX_RADIUS - START_RADIUS) * (1.0F - u * u);
    }

    private static Vec3 bodyCenter(Entity e) {
        return e.position().add(0.0, e.getBbHeight() * 0.5, 0.0);
    }

    @Override
    public void tick() {
        super.tick();
        float age = this.getFieldAge(0.0F);
        if (this.level() instanceof ServerLevel server) {
            if (this.entityData.get(START_TIME) < 0L) {
                this.entityData.set(START_TIME, server.getGameTime());
            }
            if (!this.burst) {
                if (age >= BURST_TICK) {
                    this.burst(server);
                } else {
                    this.serverField(server, (int) age, radius(age));
                }
            }
            if (age >= BURST_TICK + BURST_ANIM_TICKS) {
                this.discard();
            }
        } else if (age < BURST_TICK) {
            this.clientField((int) age, radius(age));
            this.ambientParticles(radius(age));
        }
    }

    // ------------------------------------------------------------------ server

    private void serverField(ServerLevel level, int age, float radius) {
        Vec3 center = this.position();
        AABB area = new AABB(center, center).inflate(radius + 4.0);
        Set<Integer> seen = new HashSet<>();
        long now = level.getGameTime();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !e.isSpectator())) {
            int id = e.getId();
            seen.add(id);
            double dist = bodyCenter(e).distanceTo(center);
            Double before = this.lastDistance.put(id, dist);
            if (this.slings.containsKey(id)) {
                continue;
            }
            boolean player = e instanceof Player;
            boolean flying = player && ((Player) e).getAbilities().flying;
            if (dist < radius && !flying) {
                this.makeWeightless(e);
                if (player) {
                    // a player's own client runs their drift and slingshot
                    e.resetFallDistance();
                    continue;
                }
                if (this.crossedIn(id, before, dist, now)) {
                    this.startSling(e, center, age);
                    continue;
                }
                this.keepDrifting(e);
            } else {
                this.release(e);
            }
        }
        this.lastDistance.keySet().retainAll(seen);
        this.drift.keySet().retainAll(seen);
        for (Iterator<LivingEntity> it = this.weightless.iterator(); it.hasNext(); ) {
            LivingEntity e = it.next();
            if (!e.isAlive() || !seen.contains(e.getId())) {
                e.setNoGravity(false);
                it.remove();
            }
        }
        this.tickSlings(level, center, age, radius);
        this.lastRadius = radius;
    }

    /** Crossed the old boundary by its own movement (being swallowed by the growing sphere does not count). */
    private boolean crossedIn(int id, @Nullable Double before, double dist, long now) {
        boolean crossed = before != null && before >= this.lastRadius && dist < this.lastRadius;
        Long immune = this.immuneUntil.get(id);
        return crossed && (immune == null || now >= immune);
    }

    private void makeWeightless(LivingEntity e) {
        if (!e.isNoGravity()) {
            e.setNoGravity(true);
            this.weightless.add(e);
        }
    }

    private void release(LivingEntity e) {
        if (this.weightless.remove(e)) {
            e.setNoGravity(false);
        }
        this.drift.remove(e.getId());
    }

    /**
     * Undoes air drag: if the entity's velocity is just last tick's, slightly decayed, put last tick's
     * back. Anything else (a jump, a hit, a wall, steering) is taken as the new velocity.
     */
    private void keepDrifting(LivingEntity e) {
        Vec3 v = e.getDeltaMovement();
        Vec3 last = this.drift.get(e.getId());
        boolean steering = e.xxa != 0.0F || e.zza != 0.0F;
        if (standingOnGround(e) && v.y <= 0.0) {
            // without gravity nothing presses the feet onto the floor, so the game would never see the
            // entity as on the ground and it could not jump: give it the usual downward nudge while
            // it stands, so it walks and jumps normally, then floats away once it leaves the floor
            v = new Vec3(v.x, -0.08, v.z);
            e.setDeltaMovement(v);
            this.drift.put(e.getId(), v);
            return;
        }
        if (last != null) {
            double x = decayed(v.x, last.x) && !steering ? last.x : v.x;
            double y = decayed(v.y, last.y) ? last.y : v.y;
            double z = decayed(v.z, last.z) && !steering ? last.z : v.z;
            v = new Vec3(x, y, z);
            e.setDeltaMovement(v);
        }
        this.drift.put(e.getId(), v);
    }

    /** Feet resting on (or a hair above) a solid block. */
    private static boolean standingOnGround(LivingEntity e) {
        return !e.level().noBlockCollision(e, e.getBoundingBox().move(0.0, -0.06, 0.0));
    }

    private static boolean decayed(double now, double before) {
        if (Math.abs(before) < 1.0E-4 || Math.signum(now) != Math.signum(before)) {
            return false;
        }
        double ratio = now / before;
        return ratio > 0.5 && ratio < 1.0;
    }

    private void startSling(LivingEntity e, Vec3 center, int age) {
        if (e.isPassenger()) {
            e.stopRiding();
        }
        Vec3 offset = bodyCenter(e).subtract(center);
        Vec3 dir = offset.lengthSqr() > 1.0E-6 ? offset.normalize() : new Vec3(1.0, 0.0, 0.0);
        if (!this.level().isClientSide()) {
            this.makeWeightless(e);
        }
        this.drift.remove(e.getId());
        this.slings.put(e.getId(), new Sling(e, e.position(), dir, age));
    }

    /**
     * Where the slung entity's feet belong {@code k} ticks into its slingshot, or null once it has
     * come out of the other side.
     */
    private @Nullable Vec3 slingTarget(Sling s, int k, Vec3 center, float radius) {
        LivingEntity e = s.entity;
        Vec3 feetAtCenter = center.subtract(0.0, e.getBbHeight() * 0.5, 0.0);
        int in = SLING_IN.length;
        if (k <= in) {
            return s.start.lerp(feetAtCenter, SLING_IN[Math.max(0, k - 1)]);
        }
        if (k <= in + SLING_SPIN) {
            // whirl on a little circle that opens and closes again, starting on the entry side
            int j = k - in;
            double r = SPIN_RADIUS * Math.sin(Math.PI * j / SLING_SPIN);
            double a = Math.atan2(s.dir.z, s.dir.x) + j * SPIN_RATE;
            return feetAtCenter.add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
        }
        int out = k - in - SLING_SPIN;
        if (out > SLING_OUT.length) {
            return null;
        }
        if (s.exit == null) {
            s.exit = this.safeExit(e, center, s.dir.scale(-1.0), radius + 1.5);
        }
        return feetAtCenter.lerp(s.exit, SLING_OUT[out - 1]);
    }

    /** Server: mobs are moved straight to their spot each tick and synced every tick, so clients glide them along. */
    private void tickSlings(ServerLevel level, Vec3 center, int age, float radius) {
        for (Iterator<Sling> it = this.slings.values().iterator(); it.hasNext(); ) {
            Sling s = it.next();
            LivingEntity e = s.entity;
            if (!e.isAlive() || e.level() != level) {
                it.remove();
                continue;
            }
            int k = age - s.startTick + 1;
            Vec3 to = this.slingTarget(s, k, center, radius);
            if (to == null) {
                this.finishSling(e, s, radius, level.getGameTime());
                it.remove();
                continue;
            }
            e.setPos(to.x, to.y, to.z);
            e.setDeltaMovement(Vec3.ZERO);
            if (k > SLING_IN.length) {
                float yaw = e.getYRot() + SPIN_BODY_DEG;
                e.setYRot(yaw);
                e.setYBodyRot(yaw);
                e.setYHeadRot(yaw);
            }
            e.resetFallDistance();
            e.needsSync = true;
        }
    }

    private void finishSling(LivingEntity e, Sling s, float radius, long now) {
        e.setDeltaMovement(s.dir.scale(-SLING_EXIT_SPEED).add(0.0, 0.25, 0.0));
        e.needsSync = true;
        e.resetFallDistance();
        if (!this.level().isClientSide()) {
            this.release(e);
        }
        this.drift.remove(e.getId());
        this.lastDistance.put(e.getId(), (double) radius + 1.5);
        this.immuneUntil.put(e.getId(), now + SLING_IMMUNITY);
    }

    /** Feet position just outside the sphere along {@code dir}, pulled back towards the centre if that spot is inside blocks. */
    private Vec3 safeExit(LivingEntity e, Vec3 center, Vec3 dir, double distance) {
        double half = e.getBbHeight() * 0.5;
        for (double d = distance; d > 0.0; d -= 1.0) {
            Vec3 feet = center.add(dir.scale(d)).subtract(0.0, half, 0.0);
            AABB box = e.getBoundingBox().move(feet.subtract(e.position()));
            if (this.level().noCollision(e, box)) {
                return feet;
            }
        }
        return center.subtract(0.0, half, 0.0);
    }

    private void burst(ServerLevel level) {
        this.burst = true;
        for (LivingEntity e : this.weightless) {
            e.setNoGravity(false);
        }
        this.weightless.clear();
        this.slings.clear();
        CelestineBlastEntity.detonate(level, this.position(), 2.4F, 4.2, 1.6, 8.0F, 0.75F);
    }

    /** However the field goes away (burst, killed, chunk unloaded), give back everyone's gravity. */
    @Override
    public void onRemoval(RemovalReason reason) {
        super.onRemoval(reason);
        if (!this.level().isClientSide()) {
            for (LivingEntity e : this.weightless) {
                e.setNoGravity(false);
            }
            this.weightless.clear();
        }
    }

    // ------------------------------------------------------------------ client

    /**
     * The local player's side of the field: their drag-free drift and their slingshot. The slingshot
     * steers the player by velocity, aiming each tick at the next point of the path, so the client
     * moves them smoothly (with normal collisions) instead of teleporting them.
     */
    private void clientField(int age, float radius) {
        Vec3 center = this.position();
        long now = this.level().getGameTime();
        for (Player player : this.level().getEntitiesOfClass(Player.class, new AABB(center, center).inflate(radius + 4.0),
                p -> p.isLocalPlayer() && p.isAlive() && !p.isSpectator())) {
            int id = player.getId();
            double dist = bodyCenter(player).distanceTo(center);
            Double before = this.lastDistance.put(id, dist);
            Sling sling = this.slings.get(id);
            if (sling == null && dist < radius && !player.getAbilities().flying && this.crossedIn(id, before, dist, now)) {
                this.startSling(player, center, age);
                sling = this.slings.get(id);
            }
            if (sling != null) {
                Vec3 to = this.slingTarget(sling, age - sling.startTick + 1, center, radius);
                if (to == null) {
                    this.finishSling(player, sling, radius, now);
                    this.slings.remove(id);
                } else {
                    player.setDeltaMovement(to.subtract(player.position()));
                    player.resetFallDistance();
                }
                continue;
            }
            if (dist < radius && player.isNoGravity() && !player.getAbilities().flying) {
                this.keepDrifting(player);
            } else {
                this.drift.remove(id);
            }
        }
        this.lastRadius = radius;
    }

    /** Celestine motes drifting inside the sphere and sparkles along its surface. */
    private void ambientParticles(float radius) {
        Level level = this.level();
        RandomSource random = this.random;
        Vec3 c = this.position();
        int[] palette = CelestineSpellEntity.PALETTE;
        for (int i = 0; i < 6; i++) {
            Vec3 n = CelestineOrbEntity.randomUnit(random);
            Vec3 p = c.add(n.scale(radius * 0.98));
            level.addParticle(new DustParticleOptions(palette[2 + random.nextInt(palette.length - 2)], 1.6F), p.x, p.y, p.z, 0.0, 0.0, 0.0);
        }
        for (int i = 0; i < 3; i++) {
            Vec3 n = CelestineOrbEntity.randomUnit(random);
            Vec3 p = c.add(n.scale(Math.cbrt(random.nextDouble()) * radius));
            level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, n.x * 0.02, n.y * 0.02, n.z * 0.02);
        }
    }

    // ------------------------------------------------------------------ misc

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
        return distanceSqr < 192.0 * 192.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
