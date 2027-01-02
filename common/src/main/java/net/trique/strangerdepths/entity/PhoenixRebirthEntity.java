package net.trique.strangerdepths.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.registry.ModEntities;

/**
 * The rebirth: where a Phoenix bearer rises again, a big flame cross spins up around them and
 * explodes. {@link #SPIN} ticks of spin-up, then a {@link #EXPLODE}-tick (0.5 s) explosion.
 */
public class PhoenixRebirthEntity extends SpellEntity {

    public static final int SPIN = 8;
    public static final int EXPLODE = 10;
    public static final int END = SPIN + EXPLODE;
    /** Height of the cross above the feet: the middle of a player. */
    public static final float CENTER_Y = 0.95F;

    private int lastClientAge = Integer.MIN_VALUE;

    public PhoenixRebirthEntity(EntityType<? extends PhoenixRebirthEntity> type, Level level) {
        super(type, level);
    }

    public static void spawn(ServerLevel level, Vec3 pos, float yRot) {
        PhoenixRebirthEntity rebirth = new PhoenixRebirthEntity(ModEntities.PHOENIX_REBIRTH.get(), level);
        rebirth.snapTo(pos.x, pos.y, pos.z, yRot, 0.0F);
        rebirth.startSpell();
        level.addFreshEntity(rebirth);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel server) {
            if (this.getSpellAge(0.0F) >= END + 2) {
                this.discard();
            }
            return;
        }
        int age = (int) this.getSpellAge(0.0F);
        if (this.lastClientAge == Integer.MIN_VALUE) {
            this.lastClientAge = Math.min(age, SPIN) - 1;
        }
        for (int t = this.lastClientAge + 1; t <= age; t++) {
            if (t == SPIN) {
                this.explosionParticles();
            }
        }
        this.lastClientAge = Math.max(this.lastClientAge, age);
        if (age < SPIN) {
            this.spinParticles(age);
        }
    }

    private void spinParticles(int age) {
        RandomSource random = this.random;
        double r = 2.0 + age * 0.4;
        for (int i = 0; i < 4; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            this.level().addParticle(ParticleTypes.FLAME,
                    this.getX() + Math.cos(a) * r, this.getY() + CENTER_Y, this.getZ() + Math.sin(a) * r,
                    -Math.cos(a) * 0.25, 0.0, -Math.sin(a) * 0.25);
        }
    }

    private void explosionParticles() {
        Level level = this.level();
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY() + CENTER_Y;
        double z = this.getZ();
        level.addAlwaysVisibleParticle(ParticleTypes.EXPLOSION_EMITTER, true, x, y, z, 0.0, 0.0, 0.0);
        for (int i = 0; i < 120; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double up = (random.nextDouble() - 0.35) * 0.8;
            double speed = 0.45 + random.nextDouble() * 0.55;
            level.addAlwaysVisibleParticle(random.nextFloat() < 0.8F ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME, true,
                    x, y, z, Math.cos(a) * speed, up, Math.sin(a) * speed);
        }
        for (int i = 0; i < 25; i++) {
            level.addAlwaysVisibleParticle(ParticleTypes.LAVA, true, x, y, z, 0.0, 0.0, 0.0);
        }
        for (int i = 0; i < 90; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double r = Math.sqrt(random.nextDouble()) * 6.0;
            int color = Util.getRandom(PhoenixSpellEntity.PALETTE, random);
            level.addAlwaysVisibleParticle(new DustParticleOptions(color, 2.4F), true,
                    x + Math.cos(a) * r, y + (random.nextDouble() - 0.4) * 3.0, z + Math.sin(a) * r, 0.0, 0.0, 0.0);
        }
    }
}
