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
 * The yasharium spells.
 *
 * WAND (the Yasharium Wand's reveal): cast at the caster's feet, it reveals the 32x32x32 cube around them. A
 * yasharium sigil blooms on the ground under them and a green wave runs out along the ground to the edge of the
 * cube in {@link #WAVE_TICKS} ticks; the revealed things light up as the wave passes them. For
 * {@link #REVEAL_TICKS} ticks everything the Yashar Visor shows (ores, containers, valuables) and every mob in
 * the cube shows through walls to every player nearby, like a Spelunker effect without the effect (drawn by the
 * client, see YasharSight). Nothing is healed and no effect is given.
 * ORE: a single horizontal sigil left by a broken yasharium ore, growing for 0.25 s, then bursting (in 0.25 s);
 * at the burst every friendly living thing (anything that is not a monster and is not healed by harming, i.e.
 * undead) in the 16x16x16 cube around it gets Instant Health III and Regeneration III for 5 seconds.
 *
 * All animation is computed on the client from the synced start time.
 */
public class YashariumSpellEntity extends Entity {

    /** Half the side of the cube the wand reveals. */
    public static final double REVEAL_REACH = 16.0;
    /** Ticks the wand's ground wave takes to reach the edge of the cube. */
    public static final float WAVE_TICKS = 16.0F;
    /** How long the wand's reveal lasts after the cast. */
    public static final int REVEAL_TICKS = 20 * 20;
    /** Ticks over which the revealed outlines shrink away at the end. */
    public static final float REVEAL_FADE_TICKS = 12.0F;

    public enum Kind {
        WAND(0, (int) WAVE_TICKS, REVEAL_TICKS), ORE(0, 5, 5);

        /** Unused by both spells; kept so the timing fields stay together. */
        public final int formTicks;
        /** Ticks until the burst (the wand: the wave reaching the edge of the cube, with its sound). */
        public final int buildTicks;
        /** Length of what follows the burst (the wand: the reveal). */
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

    /** Half the side of the ore spell's 16x16x16 healing cube. */
    private static final double HEAL_REACH = 8.0;
    private static final int REGEN_TICKS = 100;
    private static final int AMPLIFIER = 2;

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(YashariumSpellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(YashariumSpellEntity.class, EntityDataSerializers.LONG);

    private boolean burst;
    private boolean clientCast;
    private boolean clientBurst;

    public YashariumSpellEntity(EntityType<? extends YashariumSpellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** The wand's reveal, at the caster's feet (the cube it reveals is centred one block higher, see {@link #revealCenter}). */
    public static void castFromWand(ServerLevel level, LivingEntity caster) {
        Vec3 feet = caster.position();
        spawn(level, feet, Kind.WAND);
        level.playSound(null, feet.x, feet.y, feet.z, ModSounds.YASHARIUM_SPELL_CAST.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
    }

    /** Centre of the cube a wand spell reveals: one block above where it was cast, about the caster's middle. */
    public Vec3 revealCenter() {
        return this.position().add(0.0, 1.0, 0.0);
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

    /**
     * For the client's reveal: how big the outlines of this wand spell are at {@code age}, 0..1 (1 while the
     * reveal lasts, shrinking to 0 over its last {@link #REVEAL_FADE_TICKS} ticks), or 0 for an ore spell.
     */
    public float revealStrength(float age) {
        Kind kind = this.getKind();
        if (kind != Kind.WAND) {
            return 0.0F;
        }
        return Mth.clamp((kind.lifetime() - age) / REVEAL_FADE_TICKS, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        Kind kind = this.getKind();
        float age = this.getSpellAge(0.0F);
        if (this.level() instanceof ServerLevel server) {
            if (!this.burst && age >= kind.buildTicks) {
                this.burst = true;
                if (kind == Kind.ORE) {
                    this.heal(server);
                }
                server.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.YASHARIUM_SPELL_BURST.get(),
                        SoundSource.PLAYERS, kind == Kind.WAND ? 1.6F : 1.0F, kind == Kind.WAND ? 1.25F : 1.15F);
            }
            if (age >= kind.lifetime()) {
                this.discard();
            }
        } else {
            this.clientParticles(kind, age);
        }
    }

    private void heal(ServerLevel level) {
        AABB area = new AABB(this.position(), this.position()).inflate(HEAL_REACH);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, YashariumSpellEntity::isFriendly)) {
            entity.addEffect(new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, AMPLIFIER));
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_TICKS, AMPLIFIER));
        }
    }

    private static boolean isFriendly(LivingEntity entity) {
        return entity.isAlive() && !(entity instanceof Enemy) && !entity.isInvertedHealAndHarm();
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
        if (kind == Kind.WAND) {
            if (!this.clientCast && age < kind.buildTicks) {
                this.clientCast = true;
                this.wandCastParticles(random, x, y, z);
            }
            return;
        }
        if (age >= kind.buildTicks && !this.clientBurst) {
            this.clientBurst = true;
            this.oreBurstParticles(random, x, y, z);
        }
    }

    /** The cast: a ring of green light racing out along the ground, keeping pace with the sigil's wave. */
    private void wandCastParticles(RandomSource random, double x, double y, double z) {
        double speed = REVEAL_REACH / WAVE_TICKS;
        for (int i = 0; i < 72; i++) {
            double a = i / 72.0 * Mth.TWO_PI;
            double c = Math.cos(a);
            double s = Math.sin(a);
            this.particle(i % 3 == 0 ? ParticleTypes.END_ROD : dust(random, 1.6F), x + c * 0.6, y + 0.15, z + s * 0.6,
                    c * speed, 0.0, s * speed);
        }
        for (int i = 0; i < 24; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double r = random.nextDouble() * 1.5;
            this.particle(dust(random, 1.2F), x + Math.cos(a) * r, y + 0.1, z + Math.sin(a) * r,
                    0.0, 0.08 + random.nextDouble() * 0.12, 0.0);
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
