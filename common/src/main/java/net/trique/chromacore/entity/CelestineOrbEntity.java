package net.trique.chromacore.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.trique.chromacore.block.WallCelestineSpikeBlock;
import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The big translucent celestine sphere fired by the Celestine Hammer (and, a quarter of the size, by the
 * Celestine Shard). The entity's position is the sphere's centre. It flies straight at what the caster aimed
 * at, barely pulled down by gravity, and blows up ({@link CelestineBlastEntity}) when it touches a block or
 * an entity, or on its own after {@link #FUSE_TICKS} ticks. Movement is simulated identically on both sides,
 * so it looks smooth.
 * <p>
 * Only blocks with a collision box stop it: it passes through grass, bushes, flowers and the like. When it
 * touches a Celestine Spike (vertical or placed sideways), the spike's column answers with an orb of its own, fired from the far tip of the
 * column in the direction that tip points (see {@link #relayFromSpikes}).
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

    /** A spike column answers at most once in this many ticks, so two facing columns cannot ping-pong forever. */
    private static final int SPIKE_RELAY_COOLDOWN = 10;
    /** How many spike-to-spike hops one hammer shot may chain through. */
    private static final int MAX_RELAYS = 16;
    /** Longest spike column that is followed to its tip. */
    private static final int MAX_COLUMN = 64;
    /** Server: when each spike column (by its tip) last fired, per level. */
    private static final Map<ServerLevel, Map<BlockPos, Long>> SPIKE_FIRED = Collections.synchronizedMap(new WeakHashMap<>());

    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(CelestineOrbEntity.class, EntityDataSerializers.FLOAT);

    private @Nullable UUID ownerId;
    private int age;
    /** The blast leaves the owner alone. */
    private boolean sparesOwner;
    /** How many spike columns this orb's chain has passed through already. */
    private int relays;

    public CelestineOrbEntity(EntityType<? extends CelestineOrbEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void launch(ServerLevel level, LivingEntity caster) {
        launch(level, caster, caster.getLookAngle(), false, 1.0F);
    }

    /**
     * Sends an orb from the caster's eyes along {@code direction} (unit length). With
     * {@code sparesOwner} its blast does not throw the caster (the Celestine Shield's answer).
     */
    public static void launch(ServerLevel level, LivingEntity caster, Vec3 direction, boolean sparesOwner) {
        launch(level, caster, direction, sparesOwner, 1.0F);
    }

    /** As above, for an orb {@code scale} times the hammer's (size, reach, blast). */
    public static void launch(ServerLevel level, LivingEntity caster, Vec3 direction, boolean sparesOwner, float scale) {
        Vec3 start = caster.getEyePosition().add(direction.scale(1.6 * Math.max(scale, 0.5F)));
        spawn(level, start, direction, caster.getUUID(), sparesOwner, scale, 0);
    }

    private static CelestineOrbEntity spawn(ServerLevel level, Vec3 start, Vec3 direction, @Nullable UUID owner,
                                            boolean sparesOwner, float scale, int relays) {
        CelestineOrbEntity orb = new CelestineOrbEntity(ModEntities.CELESTINE_ORB.get(), level);
        float yaw = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * Mth.RAD_TO_DEG);
        orb.snapTo(start.x, start.y, start.z, yaw, pitch);
        orb.setDeltaMovement(direction.scale(SPEED));
        orb.ownerId = owner;
        orb.sparesOwner = sparesOwner;
        orb.relays = relays;
        orb.entityData.set(SCALE, scale);
        level.addFreshEntity(orb);
        level.playSound(null, orb, ModSounds.CELESTINE_ORB_FLY.get(), SoundSource.PLAYERS, 1.6F * scale,
                Math.min(1.0F / Mth.sqrt(scale), 2.0F));
        return orb;
    }

    /** 0..1 swell right after the launch; the contact radii follow it. */
    public static float growth(float age) {
        float x = Mth.clamp(age / GROW_TICKS, 0.0F, 1.0F);
        float u = 1.0F - x;
        return 0.25F + 0.75F * (1.0F - u * u * u);
    }

    /** Size relative to the hammer's orb. */
    public float getScale() {
        return this.entityData.get(SCALE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SCALE, 1.0F);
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

    private double blockReach() {
        return BLOCK_CONTACT * growth(this.age) * this.getScale();
    }

    /** Where the sphere touches something on its way from {@code from} to {@code to}, or null. */
    private @Nullable Vec3 findImpact(ServerLevel level, Vec3 from, Vec3 to) {
        double blockReach = this.blockReach();
        double entityReach = ENTITY_CONTACT * growth(this.age) * this.getScale();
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
                if (distanceSqr(p, e.getBoundingBox()) <= entityReach * entityReach) {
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
                if (distanceSqr(center, box.move(pos)) <= reachSqr) {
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

    private static double distanceSqr(Vec3 p, AABB bb) {
        double dx = Math.max(bb.minX - p.x, Math.max(0.0, p.x - bb.maxX));
        double dy = Math.max(bb.minY - p.y, Math.max(0.0, p.y - bb.maxY));
        double dz = Math.max(bb.minZ - p.z, Math.max(0.0, p.z - bb.maxZ));
        return dx * dx + dy * dy + dz * dz;
    }

    private void explode(ServerLevel level, Vec3 at) {
        Entity owner = this.ownerId != null ? level.getEntity(this.ownerId) : null;
        CelestineBlastEntity.detonate(level, at, owner, this.sparesOwner, this.getScale());
        // a little slack: the ray stop sits exactly at the contact distance
        this.relayFromSpikes(level, at, this.blockReach() + 0.05);
        this.discard();
    }

    // ---------------------------------------------------------------- celestine spike relay

    /**
     * Every Celestine Spike column the sphere touches at {@code at} fires an orb of the same size from its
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
            Vec3 start = Vec3.atCenterOf(tip).add(direction.scale(1.0));
            spawn(level, start, direction, null, false, this.getScale(), this.relays + 1);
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
        float scale = this.getScale();
        float r = RADIUS * growth(this.age) * scale;
        int dust = Math.max(1, Math.round(4 * scale));
        for (int i = 0; i < dust; i++) {
            Vec3 n = randomUnit(random);
            Vec3 p = center.add(n.scale(r * 0.95));
            int color = CelestineSpellEntity.PALETTE[2 + random.nextInt(CelestineSpellEntity.PALETTE.length - 2)];
            level.addParticle(new DustParticleOptions(color, (1.4F + random.nextFloat()) * Math.max(scale, 0.5F)), p.x, p.y, p.z, 0.0, 0.0, 0.0);
        }
        int rods = scale < 1.0F ? 1 : 2;
        for (int i = 0; i < rods; i++) {
            Vec3 n = randomUnit(random);
            Vec3 p = center.add(n.scale(r * 0.8));
            level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z,
                    n.x * 0.05 * scale - velocity.x * 0.08, n.y * 0.05 * scale - velocity.y * 0.08, n.z * 0.05 * scale - velocity.z * 0.08);
        }
        if (this.age % (scale < 1.0F ? 4 : 2) == 0) {
            Vec3 n = randomUnit(random);
            Vec3 p = center.add(n.scale(r * 0.6));
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, n.x * 0.2 * scale, n.y * 0.2 * scale, n.z * 0.2 * scale);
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
        this.sparesOwner = input.getBooleanOr("SparesOwner", false);
        this.relays = input.getIntOr("Relays", 0);
        this.entityData.set(SCALE, input.getFloatOr("Scale", 1.0F));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (this.ownerId != null) {
            output.store("Owner", UUIDUtil.CODEC, this.ownerId);
        }
        output.putInt("Age", this.age);
        output.putBoolean("SparesOwner", this.sparesOwner);
        output.putInt("Relays", this.relays);
        output.putFloat("Scale", this.getScale());
    }
}
