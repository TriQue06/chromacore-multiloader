package net.trique.strangerdepths.entity;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.registry.ModEntities;
import net.trique.strangerdepths.registry.ModSounds;
import org.jspecify.annotations.Nullable;

/**
 * The Celestine Hammer orb's explosion. It breaks no blocks and deals no damage: it hurls everything
 * alive around it outwards from the centre, hard. The rest is show, drawn by CelestineBlastRenderer
 * from the synced start time: a blinding flash, a glassy shockwave sphere and two shockwave rings
 * racing out, and a celestine spell (rune circle plus rune rings above and below) blooming in the
 * middle, spinning down and fading.
 * <p>
 * When two orbs collide it is a resonance blast ({@link #resonate}): three times the size and the force, in slower
 * motion, with more rings, a light on the surroundings and an echo.
 */
public class CelestineBlastEntity extends SpellEntity {

    public static final int LIFETIME = 40;
    /** A resonance blast is this many times as big, as loud and as strong. */
    public static final float RESONANCE = 3.0F;
    /** It is so big that it plays this much slower. */
    public static final float RESONANCE_SLOWDOWN = 1.5F;
    /** Lift that throws things three times as high; the height grows faster than the speed. */
    private static final double RESONANCE_LIFT = 1.9;
    /** Ticks after a resonance blast at which its bang echoes. */
    private static final int[] ECHOES = {9, 20};
    /** The server takes players that move faster than 10 blocks/tick for cheaters and puts them back. */
    private static final double MAX_PLAYER_SPEED = 9.5;
    /** Everything alive within this many blocks of the centre is thrown. */
    public static final double RADIUS = 9.0;
    /** Launch speed (blocks/tick) right at the centre and at the edge of the blast. */
    private static final double PUSH_CENTER = 3.4;
    private static final double PUSH_EDGE = 1.0;
    /**
     * Upward launch speed, separate from the outward knockback: about 11 blocks of height right at
     * the centre (enough for real fall damage), about 5 at the edge.
     */
    private static final double LIFT_CENTER = 1.45;
    private static final double LIFT_EDGE = 0.9;

    /** Size of the whole show relative to the hammer's blast (the wand's field bursts much bigger). */
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(CelestineBlastEntity.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Boolean> RESONANT = SynchedEntityData.defineId(CelestineBlastEntity.class, EntityDataSerializers.BOOLEAN);

    private boolean burstShown;

    public CelestineBlastEntity(EntityType<? extends CelestineBlastEntity> type, Level level) {
        super(type, level);
    }

    /**
     * The Celestine Hammer's blast at {@code scale} times the orb's size: the show, the reach, the outward throw
     * and the lift all shrink with it, and the bang is quieter and higher. It does not throw {@code spared}.
     */
    public static void detonate(ServerLevel level, Vec3 at, float scale, @Nullable Entity spared) {
        float pitch = (0.95F + level.getRandom().nextFloat() * 0.1F) / Mth.sqrt(scale);
        spawnBlast(level, at, scale, 5.0F * scale, Math.min(pitch, 2.0F));
        knockback(level, at, RADIUS * scale, PUSH_CENTER * scale, PUSH_EDGE * scale, scale, spared);
    }

    /**
     * A blast {@code scale} times the hammer's size (radius, rings, runes), throwing things at
     * {@code pushCenter} blocks/tick in the middle down to {@code pushEdge} at its edge.
     */
    public static void detonate(ServerLevel level, Vec3 at, float scale, double pushCenter, double pushEdge, float volume, float pitch) {
        spawnBlast(level, at, scale, volume, pitch);
        knockback(level, at, RADIUS * scale, pushCenter, pushEdge, 1.0, null);
    }

    /** Two orbs collided at {@code at}: one blast, three times the hammer's in every way. */
    public static void resonate(ServerLevel level, Vec3 at) {
        CelestineBlastEntity blast = spawnBlast(level, at, RESONANCE, 5.0F * RESONANCE, 0.6F);
        blast.entityData.set(RESONANT, true);
        level.playSound(null, at.x, at.y, at.z, ModSounds.CELESTINE_ORB_RESONATE.get(), SoundSource.PLAYERS, 5.0F * RESONANCE, 1.0F);
        knockback(level, at, RADIUS * RESONANCE, PUSH_CENTER * RESONANCE, PUSH_EDGE * RESONANCE, RESONANCE_LIFT, null);
    }

    private static CelestineBlastEntity spawnBlast(ServerLevel level, Vec3 at, float scale, float volume, float pitch) {
        CelestineBlastEntity blast = new CelestineBlastEntity(ModEntities.CELESTINE_BLAST.get(), level);
        blast.snapTo(at.x, at.y, at.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        blast.startSpell();
        blast.entityData.set(SCALE, scale);
        level.addFreshEntity(blast);
        level.playSound(null, at.x, at.y, at.z, ModSounds.CELESTINE_ORB_EXPLODE.get(), SoundSource.PLAYERS, volume, pitch);
        return blast;
    }

    private static void knockback(ServerLevel level, Vec3 center, double radius, double pushCenter, double pushEdge,
                                  double liftScale, @Nullable Entity spared) {
        AABB area = new AABB(center, center).inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != spared && e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand))) {
            if (target instanceof Player player && player.isCreative() && player.getAbilities().flying) {
                continue;
            }
            Vec3 offset = bodyCenter(target).subtract(center);
            double dist = offset.length();
            if (dist > radius) {
                continue;
            }
            launch(target, offset, dist, radius, pushCenter, pushEdge, liftScale);
        }
    }

    static void launchFromHammerBlast(Entity target, Vec3 offset) {
        launch(target, offset, offset.length(), RADIUS, PUSH_CENTER, PUSH_EDGE, 1.0);
    }

    private static void launch(Entity target, Vec3 offset, double distance, double radius,
                               double pushCenter, double pushEdge, double liftScale) {
        Vec3 dir = distance > 1.0E-3 ? offset.scale(1.0 / distance) : Vec3.ZERO;
        double falloff = Math.max(0.0, 1.0 - distance / radius);
        double resistance = target instanceof LivingEntity living
                ? Mth.clamp(living.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE), 0.0, 1.0) : 0.0;
        double power = Mth.lerp(falloff, pushEdge, pushCenter) * (1.0 - resistance * 0.75);
        double lift = Mth.lerp(falloff, LIFT_EDGE, LIFT_CENTER) * liftScale * (1.0 - resistance * 0.75);
        Vec3 current = target.getDeltaMovement();
        Vec3 motion = new Vec3(current.x * 0.2 + dir.x * power, lift, current.z * 0.2 + dir.z * power);
        if (target instanceof Player && motion.length() > MAX_PLAYER_SPEED) {
            motion = motion.normalize().scale(MAX_PLAYER_SPEED);
        }
        target.setDeltaMovement(motion);
        target.syncVelocity = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SCALE, 1.0F);
        builder.define(RESONANT, false);
    }

    public float getScale() {
        return this.entityData.get(SCALE);
    }

    public boolean isResonant() {
        return this.entityData.get(RESONANT);
    }

    /** Ticks into the show, which a resonance blast plays slower. */
    public float getShowAge(float partialTicks) {
        float age = this.getSpellAge(partialTicks);
        return this.isResonant() ? age / RESONANCE_SLOWDOWN : age;
    }

    /** The light level a resonance blast casts on the world around it, flaring up and dying down in steps. */
    public int getLight() {
        float age = this.getSpellAge(0.0F);
        if (!this.isResonant() || age >= 27.0F) {
            return 0;
        }
        return age < 9.0F ? 15 : age < 18.0F ? 10 : 5;
    }

    @Override
    public void tick() {
        super.tick();
        float age = this.getShowAge(0.0F);
        if (this.level() instanceof ServerLevel server) {
            this.echo(server);
            if (age >= LIFETIME) {
                this.discard();
            }
            return;
        }
        if (!this.burstShown) {
            this.burstShown = true;
            if (age < 6.0F) {
                this.burstParticles();
            }
        }
        this.lingerParticles((int) age);
    }

    /** The bang of a resonance blast rolls back, deeper and quieter each time. */
    private void echo(ServerLevel level) {
        if (!this.isResonant()) {
            return;
        }
        for (int i = 0; i < ECHOES.length; i++) {
            if (this.tickCount == ECHOES[i]) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.CELESTINE_ORB_EXPLODE.get(),
                        SoundSource.PLAYERS, 5.0F * RESONANCE / (2 + i * 2), 0.55F - 0.05F * i);
            }
        }
    }

    /** One violent spray of light, dust, sparks and wind at the moment of the blast. */
    private void burstParticles() {
        Level level = this.level();
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        float scale = this.getScale();
        int more = this.isResonant() ? 3 : scale > 1.0F ? 2 : 1;
        level.addAlwaysVisibleParticle(ColorParticleOption.create(ParticleTypes.FLASH, 0xFF4FBEF9), true, x, y, z, 0.0, 0.0, 0.0);
        level.addAlwaysVisibleParticle(ColorParticleOption.create(ParticleTypes.FLASH, 0xFFCDF6F9), true, x, y, z, 0.0, 0.0, 0.0);
        level.addAlwaysVisibleParticle(ParticleTypes.GUST_EMITTER_LARGE, true, x, y, z, 0.0, 0.0, 0.0);
        for (int i = 0; i < 150 * more; i++) {
            Vec3 n = randomDirection(random);
            double speed = (0.6 + random.nextDouble() * 1.0) * Math.sqrt(scale);
            level.addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, x, y, z, n.x * speed, n.y * speed, n.z * speed);
        }
        for (int i = 0; i < 60; i++) {
            Vec3 n = randomDirection(random);
            double speed = 0.8 + random.nextDouble() * 0.9;
            level.addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, true, x, y, z, n.x * speed, n.y * speed, n.z * speed);
        }
        // dust hardly keeps its velocity, so it is scattered through the blast volume instead
        for (int i = 0; i < 220 * more; i++) {
            Vec3 n = randomDirection(random);
            double r = Math.cbrt(random.nextDouble()) * 7.0 * scale;
            int color = Util.getRandom(CelestineSpellEntity.PALETTE, random);
            level.addAlwaysVisibleParticle(new DustParticleOptions(color, 1.8F + random.nextFloat() * 1.6F), true,
                    x + n.x * r, y + n.y * r, z + n.z * r, 0.0, 0.0, 0.0);
        }
        // a flat ring of light along the shockwave rings
        for (int i = 0; i < 90 * more; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double speed = (1.2 + random.nextDouble() * 0.5) * Math.sqrt(scale);
            level.addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, x, y, z,
                    Math.cos(a) * speed, (random.nextDouble() - 0.5) * 0.08, Math.sin(a) * speed);
        }
    }

    /** Slowly falling celestine motes while the runes spin down. */
    private void lingerParticles(int age) {
        if (age < 4 || age > 34) {
            return;
        }
        Level level = this.level();
        RandomSource random = this.random;
        for (int i = 0; i < 4; i++) {
            Vec3 n = randomDirection(random);
            double r = Math.sqrt(random.nextDouble()) * 8.0 * this.getScale();
            int color = brightColor(CelestineSpellEntity.PALETTE, random);
            level.addParticle(new DustParticleOptions(color, 1.0F + random.nextFloat()),
                    this.getX() + n.x * r, this.getY() + n.y * r * 0.5, this.getZ() + n.z * r, 0.0, -0.05, 0.0);
        }
        if (age % 2 == 0) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double r = (2.0 + random.nextDouble() * 6.0) * this.getScale();
            level.addParticle(ParticleTypes.END_ROD, this.getX() + Math.cos(a) * r, this.getY(), this.getZ() + Math.sin(a) * r,
                    0.0, 0.04, 0.0);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return distanceSqr < 192.0 * 192.0;
    }
}
