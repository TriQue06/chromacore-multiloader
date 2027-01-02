package net.trique.strangerdepths.entity;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.block.WallCelestineSpikeBlock;
import net.trique.strangerdepths.registry.ModBlocks;
import net.trique.strangerdepths.registry.ModEntities;
import net.trique.strangerdepths.registry.ModSounds;
import net.trique.strangerdepths.util.Easing;
import org.jspecify.annotations.Nullable;

/**
 * The big translucent celestine sphere fired by the Celestine Hammer.
 * The entity's position is the sphere's centre. It flies straight at what the caster aimed
 * at, barely pulled down by gravity, and blows up ({@link CelestineBlastEntity}) when it touches a block or
 * an entity, or on its own after {@link #FUSE_TICKS} ticks. Movement is simulated identically on both sides,
 * so it looks smooth.
 * <p>
 * Only blocks with a collision box stop it: it passes through grass, bushes, flowers and the like. When it
 * touches a Celestine Spike (vertical or placed sideways), the spike's column answers with an orb of its own, fired from the far tip of the
 * column in the direction that tip points (see {@link #relayFromSpikes}).
 * <p>
 * Two orbs that run into each other resonate: both are spent in one explosion three times the size (see {@link #findMeeting}).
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

    /** Two spheres meet when their centres are this close, at full size: they visibly overlap a little. */
    private static final double ORB_CONTACT = 3.4;
    /** Slower than this (blocks/tick) towards each other is flying side by side, not colliding. */
    private static final double MIN_CLOSING_SPEED = 0.1;

    /** A spike column answers at most once in this many ticks, so two facing columns cannot ping-pong forever. */
    private static final int SPIKE_RELAY_COOLDOWN = 10;
    /** How many spike-to-spike hops one hammer shot may chain through. */
    private static final int MAX_RELAYS = 16;
    /** Longest spike column that is followed to its tip. */
    private static final int MAX_COLUMN = 64;
    /** Server: when each spike column (by its tip) last fired, per level. */
    private static final Map<ServerLevel, Map<BlockPos, Long>> SPIKE_FIRED = Collections.synchronizedMap(new WeakHashMap<>());

    private @Nullable UUID ownerId;
    private int age;
    /** How many spike columns this orb's chain has passed through already. */
    private int relays;
    /** Server: where this orb was before its last move, and the game time of that move. */
    private Vec3 lastPosition = Vec3.ZERO;
    private long lastMove = -1L;

    public CelestineOrbEntity(EntityType<? extends CelestineOrbEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void launch(ServerLevel level, LivingEntity caster) {
        Vec3 direction = caster.getLookAngle();
        Vec3 start = caster.getEyePosition().add(direction.scale(1.6));
        spawn(level, start, direction, caster.getUUID(), 0);
    }

    private static void spawn(ServerLevel level, Vec3 start, Vec3 direction, @Nullable UUID owner, int relays) {
        CelestineOrbEntity orb = new CelestineOrbEntity(ModEntities.CELESTINE_ORB.get(), level);
        float yaw = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * Mth.RAD_TO_DEG);
        orb.snapTo(start.x, start.y, start.z, yaw, pitch);
        orb.setDeltaMovement(direction.scale(SPEED));
        orb.ownerId = owner;
        orb.relays = relays;
        level.addFreshEntity(orb);
        level.playSound(null, orb, ModSounds.CELESTINE_ORB_FLY.get(), SoundSource.PLAYERS, 1.6F, 1.0F);
    }

    /** 0..1 swell right after the launch; the contact radii follow it. */
    public static float growth(float age) {
        return 0.25F + 0.75F * Easing.outCubic(Easing.progress(age, 0.0F, GROW_TICKS));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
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
            Meeting meeting = this.findMeeting(server, from, velocity);
            if (meeting != null && (hit == null || meeting.time * velocity.length() <= hit.distanceTo(from))) {
                CelestineBlastEntity.resonate(server, meeting.at);
                meeting.other.discard();
                this.discard();
                return;
            }
            if (hit != null) {
                this.explode(server, hit);
                return;
            }
            if (this.age >= FUSE_TICKS) {
                this.explode(server, from);
                return;
            }
            this.lastPosition = from;
            this.lastMove = server.getGameTime();
        } else {
            this.trailParticles(from, velocity);
        }

        this.setPos(to);
        this.setDeltaMovement(velocity.x, velocity.y - GRAVITY, velocity.z);
    }

    /** Two orbs touching: the other one, when during this tick (0..1), and the point halfway between them. */
    private record Meeting(CelestineOrbEntity other, double time, Vec3 at) {
    }

    /**
     * The first orb this one runs into during this tick, or null. Two orbs flying at each other close in by more than
     * three blocks per tick, so their whole paths are compared and not just where they end up.
     */
    private @Nullable Meeting findMeeting(ServerLevel level, Vec3 from, Vec3 velocity) {
        Meeting first = null;
        AABB area = new AABB(from, from.add(velocity)).inflate(ORB_CONTACT + SPEED * 2.0);
        for (CelestineOrbEntity other : level.getEntitiesOfClass(CelestineOrbEntity.class, area, e -> e != this && e.isAlive())) {
            // the other orb's path during this same tick, whether it has moved already or not
            boolean moved = other.lastMove == level.getGameTime();
            Vec3 otherFrom = moved ? other.lastPosition : other.position();
            Vec3 otherVelocity = moved ? other.position().subtract(other.lastPosition) : other.getDeltaMovement();
            double reach = ORB_CONTACT * 0.5 * (growth(this.age) + growth(other.age));
            double time = meetingTime(otherFrom.subtract(from), otherVelocity.subtract(velocity), reach);
            if (time <= 1.0 && (first == null || time < first.time)) {
                Vec3 here = from.add(velocity.scale(time));
                first = new Meeting(other, time, here.lerp(otherFrom.add(otherVelocity.scale(time)), 0.5));
            }
        }
        return first;
    }

    /** When something at {@code offset} moving by {@code motion} per tick comes within {@code reach}, or infinity. */
    private static double meetingTime(Vec3 offset, Vec3 motion, double reach) {
        double speedSqr = motion.lengthSqr();
        double approach = -offset.dot(motion);
        if (approach <= 0.0 || speedSqr < MIN_CLOSING_SPEED * MIN_CLOSING_SPEED) {
            return Double.POSITIVE_INFINITY;
        }
        double gap = offset.lengthSqr() - reach * reach;
        if (gap <= 0.0) {
            return 0.0;
        }
        double root = approach * approach - speedSqr * gap;
        return root < 0.0 ? Double.POSITIVE_INFINITY : (approach - Math.sqrt(root)) / speedSqr;
    }

    private double blockReach() {
        return BLOCK_CONTACT * growth(this.age);
    }

    /** Where the sphere touches something on its way from {@code from} to {@code to}, or null. */
    private @Nullable Vec3 findImpact(ServerLevel level, Vec3 from, Vec3 to) {
        double blockReach = this.blockReach();
        double entityReach = ENTITY_CONTACT * growth(this.age);
        Vec3 step = to.subtract(from);
        double length = step.length();
        Vec3 dir = length > 1.0E-6 ? step.scale(1.0 / length) : Vec3.ZERO;

        // the centre line first, so thin walls are never skipped (COLLIDER: only blocks with a collision box)
        BlockHitResult ray = level.clip(new ClipContext(from, to.add(dir.scale(blockReach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 rayStop = ray.getType() == HitResult.Type.MISS ? null : ray.getLocation().subtract(dir.scale(blockReach));

        Entity owner = this.ownerId != null ? level.getEntity(this.ownerId) : null;
        int subSteps = Math.max(1, Mth.ceil(length / 0.5));
        for (int i = 1; i <= subSteps; i++) {
            Vec3 p = from.add(step.scale((double) i / subSteps));
            if (rayStop != null && p.distanceToSqr(from) >= rayStop.distanceToSqr(from)) {
                return rayStop;
            }
            if (!this.touchedBlocks(level, p, blockReach, true).isEmpty()) {
                return p;
            }
            AABB reach = new AABB(p, p).inflate(entityReach);
            for (Entity e : level.getEntities(this, reach, e -> e != owner && e.isPickable() && !e.isSpectator() && e.isAlive())) {
                if (e.getBoundingBox().distanceToSqr(p) <= entityReach * entityReach) {
                    return p;
                }
            }
        }
        return rayStop;
    }

    /**
     * Blocks whose collision box comes within {@code reach} of {@code center} (a true sphere, not a cube, so
     * the sphere does not catch the ground diagonally below it). Blocks without a collision box never count.
     * With {@code firstOnly} it stops at the first one.
     */
    private Set<BlockPos> touchedBlocks(ServerLevel level, Vec3 center, double reach, boolean firstOnly) {
        Set<BlockPos> touched = new LinkedHashSet<>();
        CollisionContext context = CollisionContext.of(this);
        double reachSqr = reach * reach;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(center.subtract(reach, reach, reach)),
                BlockPos.containing(center.add(reach, reach, reach)))) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            VoxelShape shape = state.getCollisionShape(level, pos, context);
            if (shape.isEmpty()) {
                continue;
            }
            for (AABB box : shape.toAabbs()) {
                if (box.move(pos).distanceToSqr(center) <= reachSqr) {
                    touched.add(pos.immutable());
                    break;
                }
            }
            if (firstOnly && !touched.isEmpty()) {
                break;
            }
        }
        return touched;
    }

    private void explode(ServerLevel level, Vec3 at) {
        CelestineBlastEntity.detonate(level, at, 1.0F, null);
        // a little slack: the ray stop sits exactly at the contact distance
        this.relayFromSpikes(level, at, this.blockReach() + 0.05);
        this.discard();
    }

    // ---------------------------------------------------------------- celestine spike relay

    /**
     * Every Celestine Spike column the sphere touches at {@code at} fires an orb from its
     * far tip, in the direction that tip points. Touching any block of a column counts: the column is
     * followed in its tip direction through every spike pointing the same way, up to the last one. A column
     * whose tip is merged with an opposite spike has nowhere to fire and stays quiet.
     */
    private void relayFromSpikes(ServerLevel level, Vec3 at, double reach) {
        if (this.relays >= MAX_RELAYS) {
            return;
        }
        Set<BlockPos> tips = new LinkedHashSet<>();
        for (BlockPos pos : this.touchedBlocks(level, at, reach, false)) {
            BlockPos tip = columnTip(level, pos);
            if (tip != null) {
                tips.add(tip);
            }
        }
        if (tips.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        Map<BlockPos, Long> fired = SPIKE_FIRED.computeIfAbsent(level, l -> new HashMap<>());
        fired.values().removeIf(time -> now - time >= SPIKE_RELAY_COOLDOWN);
        for (BlockPos tip : tips) {
            if (fired.containsKey(tip)) {
                continue;
            }
            fired.put(tip, now);
            Direction facing = spikeDirection(level.getBlockState(tip));
            Vec3 direction = Vec3.atLowerCornerOf(facing.getUnitVec3i());
            // just past the tip block, so the new sphere does not touch its own column
            Vec3 start = Vec3.atCenterOf(tip).add(direction);
            spawn(level, start, direction, null, this.relays + 1);
        }
    }

    /**
     * The last spike of the column through {@code pos} in its tip direction, or null (not a spike, or a merged
     * tip). Columns are vertical Celestine Spikes or sideways (wall) ones; a column only ever holds one kind.
     */
    private static @Nullable BlockPos columnTip(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Direction facing = spikeDirection(state);
        if (facing == null) {
            return null;
        }
        BlockPos.MutableBlockPos cursor = pos.mutable();
        BlockState tipState = state;
        for (int i = 0; i < MAX_COLUMN; i++) {
            BlockState next = level.getBlockState(cursor.move(facing));
            if (spikeDirection(next) != facing || next.getBlock() != state.getBlock()) {
                cursor.move(facing.getOpposite());
                break;
            }
            tipState = next;
        }
        if (tipState.getValue(SpeleothemBlock.THICKNESS) == SpeleothemThickness.TIP_MERGE) {
            return null;
        }
        return cursor.immutable();
    }

    /** Where a Celestine Spike (vertical or sideways) points, or null for any other block. */
    private static @Nullable Direction spikeDirection(BlockState state) {
        if (state.is(ModBlocks.CELESTINE_SPIKE.get())) {
            return state.getValue(SpeleothemBlock.TIP_DIRECTION);
        }
        if (state.is(ModBlocks.WALL_CELESTINE_SPIKE.get())) {
            return state.getValue(WallCelestineSpikeBlock.FACING);
        }
        return null;
    }

    // ---------------------------------------------------------------- client

    /** Celestine dust and sparkles streaming off the sphere's surface and trailing behind it. */
    private void trailParticles(Vec3 center, Vec3 velocity) {
        Level level = this.level();
        RandomSource random = this.random;
        float r = RADIUS * growth(this.age);
        for (int i = 0; i < 4; i++) {
            Vec3 n = SpellEntity.randomDirection(random);
            Vec3 p = center.add(n.scale(r * 0.95));
            int color = SpellEntity.brightColor(CelestineSpellEntity.PALETTE, random);
            level.addParticle(new DustParticleOptions(color, 1.4F + random.nextFloat()), p.x, p.y, p.z, 0.0, 0.0, 0.0);
        }
        for (int i = 0; i < 2; i++) {
            Vec3 n = SpellEntity.randomDirection(random);
            Vec3 p = center.add(n.scale(r * 0.8));
            level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z,
                    n.x * 0.05 - velocity.x * 0.08, n.y * 0.05 - velocity.y * 0.08, n.z * 0.05 - velocity.z * 0.08);
        }
        if (this.age % 2 == 0) {
            Vec3 n = SpellEntity.randomDirection(random);
            Vec3 p = center.add(n.scale(r * 0.6));
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, n.x * 0.2, n.y * 0.2, n.z * 0.2);
        }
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
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
