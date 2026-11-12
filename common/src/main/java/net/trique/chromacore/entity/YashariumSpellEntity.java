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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;

/**
 * The yasharium healing spell.
 *
 * WAND: three yasharium sigils on the X, Y and Z planes, centred 6 blocks above the caster.
 * Formation (3 s): the first sigil appears and starts turning slowly, a second later the second,
 * a second after that the third. Then all three speed up together for 4 s, from a slow drift to a
 * blur, and burst: in 1 s they swell far bigger and fade out.
 * ORE: a single horizontal sigil left by a broken yasharium ore, growing for 0.5 s, then bursting
 * the same way.
 *
 * At the burst every friendly living thing (anything that is not a monster and is not healed by
 * harming, i.e. undead) in the 16x16x16 cube around the centre gets Instant Health III and
 * Regeneration III for 5 seconds. All animation is computed on the client from the synced start time.
 */
public class YashariumSpellEntity extends Entity {

    public enum Kind {
        WAND(60, 140, 20), ORE(0, 10, 10);

        /** Length of the formation phase, in which the sigils appear one by one. */
        public final int formTicks;
        /** Ticks until the burst. */
        public final int buildTicks;
        /** Length of the burst animation. */
        public final int burstTicks;

        Kind(int formTicks, int buildTicks, int burstTicks) {
            this.formTicks = formTicks;
            this.buildTicks = buildTicks;
            this.burstTicks = burstTicks;
        }

        public int lifetime() {
            return this.buildTicks + this.burstTicks;
        }

        static Kind byId(int id) {
            Kind[] values = values();
            return values[Mth.clamp(id, 0, values.length - 1)];
        }
    }

    /** Yasharium greens, darkest to brightest. */
    public static final int[] PALETTE = {0x0C5A1E, 0x138A2A, 0x22B53A, 0x4CD94A, 0x9BF06A, 0xD9FFB0};

    /** Half the side of the 16x16x16 healing cube. */
    private static final double REACH = 8.0;
    private static final int REGEN_TICKS = 100;
    private static final int AMPLIFIER = 2;
    public static final double WAND_HEIGHT = 6.0;
    /** Ticks between the three sigils appearing during the formation. */
    public static final int FORM_STAGGER = 20;
    /** Radius of a wand sigil at rest, in blocks (half its drawn size). */
    private static final double WAND_RADIUS = 5.0;

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(YashariumSpellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(YashariumSpellEntity.class, EntityDataSerializers.LONG);

    private boolean burst;
    private boolean clientBurst;
    private int clientFormed;

    public YashariumSpellEntity(EntityType<? extends YashariumSpellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** The wand spell, 6 blocks above the caster. */
    public static void castFromWand(ServerLevel level, LivingEntity caster) {
        spawn(level, caster.position().add(0.0, WAND_HEIGHT, 0.0), Kind.WAND);
        level.playSound(null, caster.getX(), caster.getY() + WAND_HEIGHT, caster.getZ(),
                ModSounds.YASHARIUM_SPELL_CAST.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
    }

    /** The single sigil a broken yasharium ore leaves behind. */
    public static void spawnOreBurst(ServerLevel level, Vec3 center) {
        spawn(level, center, Kind.ORE);
    }

    private static void spawn(ServerLevel level, Vec3 pos, Kind kind) {
        YashariumSpellEntity spell = new YashariumSpellEntity(ModEntities.YASHARIUM_SPELL.get(), level);
        spell.snapTo(pos.x, pos.y, pos.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        spell.entityData.set(KIND, kind.ordinal());
        spell.entityData.set(START_TIME, level.getGameTime());
        level.addFreshEntity(spell);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
        builder.define(START_TIME, -1L);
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

    @Override
    public void tick() {
        super.tick();
        Kind kind = this.getKind();
        float age = this.getSpellAge(0.0F);
        if (this.level() instanceof ServerLevel server) {
            if (!this.burst && age >= kind.buildTicks) {
                this.burst = true;
                this.heal(server);
                server.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.YASHARIUM_SPELL_BURST.get(),
                        SoundSource.PLAYERS, kind == Kind.WAND ? 1.6F : 1.0F, kind == Kind.WAND ? 1.0F : 1.15F);
            }
            if (age >= kind.lifetime()) {
                this.discard();
            }
        } else {
            this.clientParticles(kind, age);
        }
    }

    private void heal(ServerLevel level) {
        AABB area = new AABB(this.position(), this.position()).inflate(REACH);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, YashariumSpellEntity::isFriendly)) {
            entity.addEffect(new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, AMPLIFIER));
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_TICKS, AMPLIFIER));
        }
    }

    private static boolean isFriendly(LivingEntity entity) {
        return entity.isAlive() && !(entity instanceof Enemy) && !entity.isInvertedHealAndHarm();
    }

    /** A point on the unit circle of the given sigil plane (0 = XZ, 1 = XY, 2 = YZ). */
    private static Vec3 planePoint(int plane, double angle) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        return switch (plane) {
            case 1 -> new Vec3(c, s, 0.0);
            case 2 -> new Vec3(0.0, c, s);
            default -> new Vec3(c, 0.0, s);
        };
    }

    private static DustParticleOptions dust(RandomSource random, float scale) {
        return new DustParticleOptions(PALETTE[2 + random.nextInt(PALETTE.length - 2)], scale);
    }

    private void particle(ParticleOptions options, double x, double y, double z, double dx, double dy, double dz) {
        this.level().addAlwaysVisibleParticle(options, true, x, y, z, dx, dy, dz);
    }

    private void clientParticles(Kind kind, float age) {
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (age < kind.buildTicks) {
            if (kind != Kind.WAND) {
                return;
            }
            // each sigil announces itself with a ring of sparks in its own plane
            while (this.clientFormed < 3 && age >= this.clientFormed * FORM_STAGGER) {
                int plane = this.clientFormed++;
                for (int i = 0; i < 48; i++) {
                    double a = i / 48.0 * Mth.TWO_PI;
                    Vec3 p = planePoint(plane, a);
                    this.particle(dust(random, 1.3F), x + p.x * WAND_RADIUS, y + p.y * WAND_RADIUS, z + p.z * WAND_RADIUS, 0.0, 0.0, 0.0);
                    if (i % 4 == 0) {
                        this.particle(ParticleTypes.END_ROD, x + p.x * 0.5, y + p.y * 0.5, z + p.z * 0.5,
                                p.x * 0.3, p.y * 0.3, p.z * 0.3);
                    }
                }
            }
            float charge = Mth.clamp((age - kind.formTicks) / (kind.buildTicks - kind.formTicks), 0.0F, 1.0F);
            int sparks = random.nextFloat() < 0.3F + 0.7F * charge ? 1 + (int) (charge * 3.0F) : 0;
            for (int i = 0; i < sparks; i++) {
                // sparks drawn inwards as the sigils spin up
                double a = random.nextDouble() * Mth.TWO_PI;
                double b = (random.nextDouble() - 0.5) * Math.PI;
                double r = 6.0 + random.nextDouble() * 2.0;
                double dx = Math.cos(a) * Math.cos(b) * r;
                double dy = Math.sin(b) * r;
                double dz = Math.sin(a) * Math.cos(b) * r;
                this.particle(dust(random, 1.2F), x + dx, y + dy, z + dz, -dx * 0.08, -dy * 0.08, -dz * 0.08);
            }
            return;
        }
        if (this.clientBurst) {
            return;
        }
        this.clientBurst = true;
        if (kind == Kind.WAND) {
            this.wandBurstParticles(random, x, y, z);
        } else {
            this.oreBurstParticles(random, x, y, z);
        }
    }

    private void wandBurstParticles(RandomSource random, double x, double y, double z) {
        // a dense green cloud filling the healing cube
        for (int i = 0; i < 160; i++) {
            Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize()
                    .scale(Math.pow(random.nextDouble(), 0.5) * 8.0);
            this.particle(dust(random, 1.6F + random.nextFloat() * 1.4F), x + d.x, y + d.y, z + d.z, 0.0, 0.0, 0.0);
        }
        // three shockwave rings racing out along the sigil planes
        for (int plane = 0; plane < 3; plane++) {
            for (int i = 0; i < 64; i++) {
                Vec3 p = planePoint(plane, i / 64.0 * Mth.TWO_PI);
                double speed = plane == 0 ? 1.1 : 0.8;
                this.particle(ParticleTypes.END_ROD, x + p.x, y + p.y, z + p.z, p.x * speed, p.y * speed, p.z * speed);
            }
        }
        // a fountain of totem sparkles
        for (int i = 0; i < 90; i++) {
            Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
            double speed = 0.6 + random.nextDouble() * 0.9;
            this.particle(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, d.x * speed, d.y * speed + 0.2, d.z * speed);
        }
        for (int i = 0; i < 50; i++) {
            this.particle(ParticleTypes.HAPPY_VILLAGER, x + (random.nextDouble() - 0.5) * 16.0,
                    y + (random.nextDouble() - 0.5) * 16.0, z + (random.nextDouble() - 0.5) * 16.0, 0.0, 0.0, 0.0);
        }
    }

    private void oreBurstParticles(RandomSource random, double x, double y, double z) {
        for (int i = 0; i < 24; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double speed = 0.6 * (0.4 + random.nextDouble() * 0.6);
            this.particle(dust(random, 1.4F + random.nextFloat()), x, y, z, Math.cos(a) * speed, 0.05, Math.sin(a) * speed);
        }
        for (int i = 0; i < 16; i++) {
            double a = i / 16.0 * Mth.TWO_PI;
            this.particle(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, Math.cos(a) * 0.5, 0.15, Math.sin(a) * 0.5);
        }
        for (int i = 0; i < 8; i++) {
            this.particle(ParticleTypes.HAPPY_VILLAGER, x + (random.nextDouble() - 0.5) * 6.0,
                    y + (random.nextDouble() - 0.5), z + (random.nextDouble() - 0.5) * 6.0, 0.0, 0.0, 0.0);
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
