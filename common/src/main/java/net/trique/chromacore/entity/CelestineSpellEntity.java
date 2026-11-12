package net.trique.chromacore.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModSounds;

import java.util.UUID;

import static net.trique.chromacore.entity.CelestineSpellTimeline.*;

/**
 * The Celestine Wand spell's visual/sound "stage". The gameplay is the celestine field
 * ({@link CelestineFieldEntity}) cast together with it.
 * Its age is derived from the synced start game time, so a player who comes into range
 * mid-spell sees the animation at the correct point instead of from the beginning.
 */
public class CelestineSpellEntity extends Entity {

    private static final EntityDataAccessor<Long> START_TIME =
            SynchedEntityData.defineId(CelestineSpellEntity.class, EntityDataSerializers.LONG);

    /** Celestine palette, taken from the rune textures. */
    public static final int[] PALETTE = {0x102C9C, 0x154AC7, 0x1A68D2, 0x2A8BEF, 0x4FBEF9, 0xCDF6F9};

    private UUID ownerId;
    private int lastClientAge = Integer.MIN_VALUE;

    public CelestineSpellEntity(EntityType<? extends CelestineSpellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void cast(ServerLevel level, LivingEntity caster) {
        CelestineSpellEntity spell = new CelestineSpellEntity(ModEntities.CELESTINE_SPELL.get(), level);
        spell.snapTo(caster.getX(), caster.getY(), caster.getZ(), caster.getYRot(), 0.0F);
        spell.ownerId = caster.getUUID();
        spell.entityData.set(START_TIME, level.getGameTime());
        level.addFreshEntity(spell);
        CelestineFieldEntity.create(level, caster);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START_TIME, -1L);
    }

    /** Ticks since the spell began (with partial tick for smooth rendering). */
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
        if (this.level() instanceof ServerLevel server) {
            if (this.entityData.get(START_TIME) < 0L) {
                // spawned without cast() (e.g. /summon): start now
                this.entityData.set(START_TIME, server.getGameTime());
            }
            float age = this.getSpellAge(0.0F);
            if (age >= END) {
                this.discard();
            }
        } else {
            this.clientTick();
        }
    }

    // ------------------------------------------------------------------ client: sounds + particles

    private void clientTick() {
        int age = (int) this.getSpellAge(0.0F);
        if (this.lastClientAge == Integer.MIN_VALUE) {
            // Just appeared on this client: if the spell has only just started, play the opening
            // cues; if we joined mid-spell, skip cues that already happened.
            this.lastClientAge = age <= 4 ? -1 : age;
        }
        for (int t = this.lastClientAge + 1; t <= age; t++) {
            this.soundCue(t);
            this.burstCue(t);
        }
        this.lastClientAge = Math.max(this.lastClientAge, age);
        this.ambientParticles(age);
    }

    private void soundCue(int t) {
        if (t == 0) {
            this.playCue(ModSounds.CELESTINE_SPELL_MUSIC.get(), 3.0F);
            this.playCue(ModSounds.CELESTINE_SPELL_AWAKEN.get(), 2.5F);
        } else if (t == SURGE) {
            this.playCue(ModSounds.CELESTINE_SPELL_SURGE.get(), 4.0F);
        } else if (t == RELEASE) {
            this.playCue(ModSounds.CELESTINE_SPELL_RELEASE.get(), 3.0F);
            this.playCue(ModSounds.CELESTINE_SPELL_SERENITY.get(), 2.5F);
        }
    }

    private void playCue(SoundEvent sound, float volume) {
        this.level().playLocalSound(this.getX(), this.getY() + CIRCLE_Y * 0.5, this.getZ(),
                sound, SoundSource.PLAYERS, volume, 1.0F, false);
    }

    private DustParticleOptions dust(RandomSource random, float scale) {
        return new DustParticleOptions(PALETTE[random.nextInt(PALETTE.length)], scale);
    }

    private void burstCue(int t) {
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (t == SURGE) {
            // dust barely keeps its velocity, so the burst is placed across the whole circle disc
            for (int i = 0; i < 160; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * CIRCLE_SIZE * 0.5;
                this.level().addAlwaysVisibleParticle(this.dust(random, 2.5F), true,
                        x + Math.cos(a) * r, y + CIRCLE_Y + (random.nextDouble() - 0.5) * 0.6, z + Math.sin(a) * r,
                        0.0, 0.0, 0.0);
            }
            for (int i = 0; i < 50; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double speed = 0.35 + random.nextDouble() * 0.5;
                this.level().addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, x, y + CIRCLE_Y, z,
                        Math.cos(a) * speed, (random.nextDouble() - 0.3) * 0.2, Math.sin(a) * speed);
            }
        } else if (t == RELEASE) {
            for (int i = 0; i < 120; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double rr = random.nextDouble() * 2.0;
                this.level().addAlwaysVisibleParticle(ParticleTypes.END_ROD, true,
                        x + Math.cos(a) * rr, y + 0.5, z + Math.sin(a) * rr,
                        Math.cos(a) * 0.08, 0.5 + random.nextDouble() * 0.7, Math.sin(a) * 0.08);
            }
            for (int i = 0; i < 110; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * 7.0;
                this.level().addAlwaysVisibleParticle(this.dust(random, 2.0F), true,
                        x + Math.cos(a) * r, y + 0.3 + random.nextDouble() * CROWN_Y, z + Math.sin(a) * r,
                        0.0, 0.0, 0.0);
            }
        }
    }

    private void ambientParticles(int age) {
        Level level = this.level();
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        if (age < SURGE) {
            // glyphs drawn inward into the veil, dust rising from it
            float veilRadius = VEIL_SIZE * 0.5F;
            for (int i = 0; i < 3; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = 3.0 + random.nextDouble() * (veilRadius - 3.0);
                level.addParticle(ParticleTypes.ENCHANT, x, y + 1.0, z,
                        Math.cos(a) * r, -0.6 - random.nextDouble(), Math.sin(a) * r);
            }
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * veilRadius;
                level.addParticle(this.dust(random, 1.4F), x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r,
                        0.0, 0.4 + random.nextDouble() * 0.4, 0.0);
            }
            if (age >= 44) {
                for (int i = 0; i < 3; i++) {
                    double a = random.nextDouble() * Mth.TWO_PI;
                    double r = Math.sqrt(random.nextDouble()) * veilRadius;
                    level.addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * r, y + 0.15, z + Math.sin(a) * r,
                            0.0, 0.03 + random.nextDouble() * 0.04, 0.0);
                }
            }
        } else if (age < RELEASE) {
            // rim trails that follow the spinning circle, a light pillar, sparks
            double circleAngle = Math.toRadians(circleAngle(age) + this.getYRot());
            double rim = CIRCLE_SIZE * 0.5 * 0.93;
            for (int k = 0; k < 6; k++) {
                double a = circleAngle + k * Mth.TWO_PI / 6.0;
                level.addParticle(this.dust(random, 1.8F), x + Math.cos(a) * rim, y + CIRCLE_Y, z + Math.sin(a) * rim,
                        0.0, 0.0, 0.0);
            }
            double crownAngle = Math.toRadians(ringAngle(age, 72, 1.0F));
            double rootAngle = Math.toRadians(ringAngle(age, 76, -1.0F));
            for (int k = 0; k < 2; k++) {
                double a = crownAngle + k * Math.PI;
                double rc = CROWN_SIZE * 0.5 * 0.85;
                level.addParticle(this.dust(random, 1.3F), x + Math.cos(a) * rc, y + CROWN_Y, z + Math.sin(a) * rc, 0.0, 0.0, 0.0);
                double b = rootAngle + k * Math.PI;
                double rg = ROOT_SIZE * 0.5 * 0.85;
                level.addParticle(this.dust(random, 1.3F), x + Math.cos(b) * rg, y + ROOT_Y + 0.2, z + Math.sin(b) * rg, 0.0, 0.0, 0.0);
            }
            for (int i = 0; i < 3; i++) {
                level.addParticle(ParticleTypes.END_ROD,
                        x + (random.nextDouble() - 0.5) * 1.2, y + ROOT_Y + random.nextDouble() * 1.5, z + (random.nextDouble() - 0.5) * 1.2,
                        0.0, 0.18 + random.nextDouble() * 0.12, 0.0);
            }
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * rim;
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, x + Math.cos(a) * r, y + CIRCLE_Y + 0.1, z + Math.sin(a) * r,
                        0.0, 0.05, 0.0);
            }
        } else {
            // serenity: slow floating blue motes all around, thinning out at the end
            float calm = 1.0F - progress(age, END - 60, END);
            int count = Math.round(5 * calm);
            for (int i = 0; i < count; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * 13.0;
                level.addParticle(this.dust(random, 0.8F + random.nextFloat() * 1.0F),
                        x + Math.cos(a) * r, y + 0.2 + random.nextDouble() * 5.0, z + Math.sin(a) * r,
                        (random.nextDouble() - 0.5) * 0.2, 0.15 + random.nextDouble() * 0.2, (random.nextDouble() - 0.5) * 0.2);
            }
            if (age % 3 == 0 && calm > 0.0F) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * 10.0;
                level.addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * r, y + 0.5 + random.nextDouble() * 3.0, z + Math.sin(a) * r,
                        0.0, 0.015, 0.0);
            }
        }
    }

    // ------------------------------------------------------------------ misc entity behaviour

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
        this.ownerId = input.read("Owner", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (this.ownerId != null) {
            output.store("Owner", UUIDUtil.CODEC, this.ownerId);
        }
    }
}
