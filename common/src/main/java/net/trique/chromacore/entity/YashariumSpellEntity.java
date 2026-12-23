package net.trique.chromacore.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;

import java.util.ArrayList;
import java.util.List;

/**
 * ORE: a short reveal around a broken ore, in a 16x16x16 cube.
 * GRAVITIUM: a Ghost Glowing wave; GHOST_HIT: the dagger's single target mark.
 *
 * All animation is computed on the client from the synced start time.
 */
public class YashariumSpellEntity extends Entity {

    public static final double ORE_REACH = 8.0;
    private static final double GHOST_REACH = 8.0;
    private static final int GRAVITIUM_MARK_TICKS = 60;

    public enum Kind {
        ORE(6, 24), GRAVITIUM(5, GRAVITIUM_MARK_TICKS), GHOST_HIT(0, GRAVITIUM_MARK_TICKS);

        /** Ticks it takes for the wave to reach the edge of the cube. */
        public final int buildTicks;
        private final int revealTicks;

        Kind(int buildTicks, int revealTicks) {
            this.buildTicks = buildTicks;
            this.revealTicks = revealTicks;
        }

        public int lifetime() {
            return this.buildTicks + this.revealTicks;
        }

        static Kind byId(int id) {
            Kind[] values = values();
            return values[Mth.clamp(id, 0, values.length - 1)];
        }
    }

    /** Yasharium greens, darkest to brightest. */
    public static final int[] PALETTE = {0x0C5A1E, 0x138A2A, 0x22B53A, 0x4CD94A, 0x9BF06A, 0xD9FFB0};

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(YashariumSpellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(YashariumSpellEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<String> MARKS = SynchedEntityData.defineId(YashariumSpellEntity.class, EntityDataSerializers.STRING);

    public record MobMark(int entityId, int delay) {}
    private List<MobMark> mobMarks = List.of();

    private boolean burst;
    private boolean clientCast;

    public YashariumSpellEntity(EntityType<? extends YashariumSpellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** The single sigil a broken yasharium ore leaves behind. */
    public static void spawnOreScan(ServerLevel level, Vec3 center) {
        level.addFreshEntity(create(level, center, Kind.ORE));
    }

    public static void spawnGhostWave(ServerLevel level, Vec3 center, Class<? extends LivingEntity> targetType) {
        AABB area = new AABB(center, center).inflate(GHOST_REACH);
        spawnGhostMarks(level, center, level.getEntitiesOfClass(targetType, area,
                target -> area.contains(target.getBoundingBox().getCenter())), Kind.GRAVITIUM);
    }

    public static void markGhostHit(ServerLevel level, LivingEntity target) {
        if (target.isAlive() && !target.isSpectator()) {
            spawnGhostMarks(level, target.getBoundingBox().getCenter(), List.of(target), Kind.GHOST_HIT);
        }
    }

    private static void spawnGhostMarks(ServerLevel level, Vec3 center, List<? extends LivingEntity> targets, Kind kind) {
        StringBuilder marks = new StringBuilder();
        for (LivingEntity target : targets) {
            if (!target.isAlive() || target.isSpectator()) {
                continue;
            }
            double distance = center.distanceTo(target.getBoundingBox().getCenter());
            int delay = Math.min(kind.buildTicks,
                    Mth.ceil(distance / (GHOST_REACH * Math.sqrt(3.0)) * kind.buildTicks));
            if (!marks.isEmpty()) {
                marks.append(',');
            }
            marks.append(target.getId()).append(':').append(delay);
        }
        YashariumSpellEntity pulse = create(level, center, kind);
        pulse.entityData.set(MARKS, marks.toString());
        level.addFreshEntity(pulse);
    }

    private static YashariumSpellEntity create(ServerLevel level, Vec3 pos, Kind kind) {
        YashariumSpellEntity spell = new YashariumSpellEntity(ModEntities.YASHARIUM_SPELL.get(), level);
        spell.snapTo(pos.x, pos.y, pos.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        spell.entityData.set(KIND, kind.ordinal());
        spell.entityData.set(START_TIME, level.getGameTime());
        return spell;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
        builder.define(START_TIME, -1L);
        builder.define(MARKS, "");
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MARKS.equals(key) && this.level().isClientSide()) {
            String encoded = this.entityData.get(MARKS);
            List<MobMark> marks = new ArrayList<>();
            if (!encoded.isEmpty()) {
                for (String pair : encoded.split(",")) {
                    int sep = pair.indexOf(':');
                    marks.add(new MobMark(Integer.parseInt(pair.substring(0, sep)), Integer.parseInt(pair.substring(sep + 1))));
                }
            }
            this.mobMarks = marks;
        }
    }

    public List<MobMark> mobMarks() {
        return this.mobMarks;
    }

    public float markStrength(float age, MobMark mark) {
        float elapsed = age - mark.delay();
        return Mth.clamp(elapsed / 4.0F, 0.0F, 1.0F)
                * Mth.clamp((GRAVITIUM_MARK_TICKS - elapsed) / 5.0F, 0.0F, 1.0F);
    }

    public Kind getKind() {
        return Kind.byId(this.entityData.get(KIND));
    }

    public float getSpellAge(float partialTicks) {
        long start = this.entityData.get(START_TIME);
        if (start < 0L) {
            return this.tickCount + partialTicks;
        }
        return (float) (this.level().getGameTime() - start) + partialTicks;
    }

    /**
     * For the client's green reveal: how big the outlines are, shrinking to zero near the end.
     */
    public float revealStrength(float age) {
        return Mth.clamp((Kind.ORE.lifetime() - age) / 5.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        Kind kind = this.getKind();
        float age = this.getSpellAge(0.0F);
        if (this.level() instanceof ServerLevel server) {
            if (kind == Kind.ORE && !this.burst && age >= kind.buildTicks) {
                this.burst = true;
                server.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.YASHARIUM_SPELL_BURST.get(),
                        SoundSource.PLAYERS, 1.0F, 1.15F);
            }
            if (age >= kind.lifetime()) {
                this.discard();
            }
        } else {
            this.clientParticles(kind, age);
        }
    }

    private void particle(ParticleOptions options, double x, double y, double z, double dx, double dy, double dz) {
        this.level().addAlwaysVisibleParticle(options, true, x, y, z, dx, dy, dz);
    }

    private void clientParticles(Kind kind, float age) {
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (!this.clientCast && age < kind.buildTicks) {
            this.clientCast = true;
            double speed = (kind == Kind.ORE ? ORE_REACH : GHOST_REACH) / kind.buildTicks;
            int[] palette = kind == Kind.ORE ? PALETTE : GravitiumBurstEntity.PALETTE;
            for (int i = 0; i < 32; i++) {
                double angle = i / 32.0 * Mth.TWO_PI;
                this.particle(new DustParticleOptions(palette[2 + random.nextInt(3)], 1.0F),
                        x, y, z, Math.cos(angle) * speed, 0.0, Math.sin(angle) * speed);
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
        return distanceSqr < 160.0 * 160.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
