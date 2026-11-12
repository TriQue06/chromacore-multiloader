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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModMobEffects;
import net.trique.chromacore.registry.ModSounds;

import java.util.UUID;

import static net.trique.chromacore.entity.PhoenixSpellTimeline.*;

/**
 * The Phoenix Wand spell: a fire-themed sibling of {@link CelestineSpellEntity}. At the release,
 * every player (and every tamed companion) inside the circle receives Phoenix: if they take a lethal
 * hit while it lasts, they rise again at the spot where they received it.
 * Its age comes from the synced start time, so late arrivals see the right moment of the animation.
 */
public class PhoenixSpellEntity extends Entity {

    private static final EntityDataAccessor<Long> START_TIME =
            SynchedEntityData.defineId(PhoenixSpellEntity.class, EntityDataSerializers.LONG);

    /** Phoenix palette, darkest to lightest, taken from the circle texture. */
    public static final int[] PALETTE = {0x6D1402, 0x9F2004, 0xCC3E08, 0xF26A1F, 0xFEC15C, 0xFCE7BD};

    private UUID ownerId;
    private boolean released;
    private int lastClientAge = Integer.MIN_VALUE;

    public PhoenixSpellEntity(EntityType<? extends PhoenixSpellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void cast(ServerLevel level, LivingEntity caster) {
        PhoenixSpellEntity spell = new PhoenixSpellEntity(ModEntities.PHOENIX_SPELL.get(), level);
        spell.snapTo(caster.getX(), caster.getY(), caster.getZ(), caster.getYRot(), 0.0F);
        spell.ownerId = caster.getUUID();
        spell.entityData.set(START_TIME, level.getGameTime());
        level.addFreshEntity(spell);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START_TIME, -1L);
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
        if (this.level() instanceof ServerLevel server) {
            if (this.entityData.get(START_TIME) < 0L) {
                this.entityData.set(START_TIME, server.getGameTime());
            }
            float age = this.getSpellAge(0.0F);
            if (!this.released && age >= RELEASE) {
                this.released = true;
                this.grantRebirth(server);
            }
            if (age >= END) {
                this.discard();
            }
        } else {
            this.clientTick();
        }
    }

    private void grantRebirth(ServerLevel server) {
        Entity source = this.ownerId != null ? server.getEntity(this.ownerId) : null;
        float r = EFFECT_RADIUS;
        AABB area = new AABB(this.getX() - r, this.getY() - 4.0, this.getZ() - r,
                this.getX() + r, this.getY() + CROWN_Y + 4.0, this.getZ() + r);
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, area, PhoenixSpellEntity::canBeReborn)) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            if (dx * dx + dz * dz <= r * r) {
                target.addEffect(new MobEffectInstance(ModMobEffects.holder(ModMobEffects.PHOENIX), EFFECT_TICKS, 0, false, true, true), source);
            }
        }
    }

    /** Players and companions; never monsters. */
    private static boolean canBeReborn(LivingEntity e) {
        if (!e.isAlive() || e.isSpectator()) {
            return false;
        }
        return e instanceof Player || (e instanceof OwnableEntity ownable && ownable.getOwnerReference() != null);
    }

    // ------------------------------------------------------------------ client: sounds + particles

    private void clientTick() {
        int age = (int) this.getSpellAge(0.0F);
        if (this.lastClientAge == Integer.MIN_VALUE) {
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
            this.playCue(ModSounds.PHOENIX_SPELL_MUSIC.get(), 3.0F);
            this.playCue(ModSounds.PHOENIX_SPELL_IGNITE.get(), 2.5F);
        } else if (t == SURGE) {
            this.playCue(ModSounds.PHOENIX_SPELL_BLAZE.get(), 4.0F);
        } else if (t == RELEASE) {
            this.playCue(ModSounds.PHOENIX_SPELL_REBIRTH.get(), 3.5F);
            this.playCue(ModSounds.PHOENIX_SPELL_EMBERS.get(), 2.0F);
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
        Level level = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (t == SURGE) {
            for (int i = 0; i < 160; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * CIRCLE_SIZE * 0.5;
                level.addAlwaysVisibleParticle(this.dust(random, 2.6F), true,
                        x + Math.cos(a) * r, y + CIRCLE_Y + (random.nextDouble() - 0.5) * 0.6, z + Math.sin(a) * r,
                        0.0, 0.0, 0.0);
            }
            for (int i = 0; i < 70; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double speed = 0.4 + random.nextDouble() * 0.6;
                level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x, y + CIRCLE_Y, z,
                        Math.cos(a) * speed, (random.nextDouble() - 0.3) * 0.2, Math.sin(a) * speed);
            }
            for (int i = 0; i < 20; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = random.nextDouble() * CIRCLE_SIZE * 0.4;
                level.addAlwaysVisibleParticle(ParticleTypes.LAVA, true, x + Math.cos(a) * r, y + CIRCLE_Y, z + Math.sin(a) * r,
                        0.0, 0.0, 0.0);
            }
        } else if (t == RELEASE) {
            // a pillar of fire, then a ring of flame racing outward
            for (int i = 0; i < 140; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double rr = random.nextDouble() * 1.8;
                level.addAlwaysVisibleParticle(random.nextFloat() < 0.75F ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME, true,
                        x + Math.cos(a) * rr, y + 0.3, z + Math.sin(a) * rr,
                        Math.cos(a) * 0.06, 0.55 + random.nextDouble() * 0.8, Math.sin(a) * 0.06);
            }
            for (int i = 0; i < 90; i++) {
                double a = (i / 90.0) * Mth.TWO_PI;
                double speed = 0.8 + random.nextDouble() * 0.25;
                level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x, y + 0.4, z,
                        Math.cos(a) * speed, 0.02, Math.sin(a) * speed);
            }
            for (int i = 0; i < 110; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * 8.0;
                level.addAlwaysVisibleParticle(this.dust(random, 2.2F), true,
                        x + Math.cos(a) * r, y + 0.3 + random.nextDouble() * CROWN_Y, z + Math.sin(a) * r,
                        0.0, 0.0, 0.0);
            }
            level.addAlwaysVisibleParticle(ParticleTypes.EXPLOSION_EMITTER, true, x, y + CIRCLE_Y, z, 0.0, 0.0, 0.0);
        }
    }

    private void ambientParticles(int age) {
        Level level = this.level();
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        if (age < SURGE) {
            // flames licking up from the unfolding cross, sparks drawn inward
            float reach = RUNE_VEIL_SIZE * CROSS_SCALE * 0.35F;
            for (int i = 0; i < 4; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * reach;
                level.addParticle(ParticleTypes.SMALL_FLAME, x + Math.cos(a) * r, y + 0.15, z + Math.sin(a) * r,
                        0.0, 0.03 + random.nextDouble() * 0.05, 0.0);
            }
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * reach;
                level.addParticle(this.dust(random, 1.5F), x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r,
                        0.0, 0.4 + random.nextDouble() * 0.4, 0.0);
            }
            if (age >= 30 && random.nextFloat() < 0.4F) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = random.nextDouble() * reach;
                level.addParticle(ParticleTypes.LAVA, x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r, 0.0, 0.0, 0.0);
            }
        } else if (age < RELEASE) {
            // fire trailing the spinning rim, a column of flame in the middle
            double circleAngle = Math.toRadians(circleAngle(age) + this.getYRot());
            double rim = CIRCLE_SIZE * 0.5 * 0.93;
            for (int k = 0; k < 6; k++) {
                double a = circleAngle + k * Mth.TWO_PI / 6.0;
                level.addParticle(this.dust(random, 2.0F), x + Math.cos(a) * rim, y + CIRCLE_Y, z + Math.sin(a) * rim,
                        0.0, 0.0, 0.0);
                if (k % 2 == 0) {
                    level.addParticle(ParticleTypes.FLAME, x + Math.cos(a) * rim, y + CIRCLE_Y, z + Math.sin(a) * rim,
                            0.0, 0.02, 0.0);
                }
            }
            for (int i = 0; i < 4; i++) {
                level.addParticle(ParticleTypes.FLAME,
                        x + (random.nextDouble() - 0.5) * 1.2, y + ROOT_Y + random.nextDouble() * 1.5, z + (random.nextDouble() - 0.5) * 1.2,
                        0.0, 0.2 + random.nextDouble() * 0.15, 0.0);
            }
            if (random.nextFloat() < 0.5F) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * rim;
                level.addParticle(ParticleTypes.LAVA, x + Math.cos(a) * r, y + CIRCLE_Y, z + Math.sin(a) * r, 0.0, 0.0, 0.0);
            }
        } else {
            // embers drifting up, thinning out
            float calm = 1.0F - CelestineSpellTimeline.progress(age, END - 50, END);
            int count = Math.round(5 * calm);
            for (int i = 0; i < count; i++) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * 12.0;
                level.addParticle(this.dust(random, 0.8F + random.nextFloat()),
                        x + Math.cos(a) * r, y + 0.2 + random.nextDouble() * 4.0, z + Math.sin(a) * r,
                        (random.nextDouble() - 0.5) * 0.2, 0.2 + random.nextDouble() * 0.2, (random.nextDouble() - 0.5) * 0.2);
            }
            if (age % 2 == 0 && calm > 0.0F) {
                double a = random.nextDouble() * Mth.TWO_PI;
                double r = Math.sqrt(random.nextDouble()) * 9.0;
                level.addParticle(ParticleTypes.SMALL_FLAME, x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r,
                        0.0, 0.04, 0.0);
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
