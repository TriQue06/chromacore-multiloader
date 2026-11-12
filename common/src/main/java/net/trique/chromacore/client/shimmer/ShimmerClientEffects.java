package net.trique.chromacore.client.shimmer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.effect.CalmShimmerMobEffect;
import net.trique.chromacore.effect.ShimmerMobEffect;
import net.trique.chromacore.entity.ShimmerBurstEntity;
import net.trique.chromacore.registry.ModMobEffects;
import net.trique.chromacore.registry.ModSounds;

/**
 * Client tick for shimmer: the drinker's own heartbeat and whispers (only they hear them), lurch
 * detection for the HUD, and particles around every shimmering entity in view.
 * Called from Fabric's END_CLIENT_TICK and NeoForge's ClientTickEvent.Post.
 */
public final class ShimmerClientEffects {

    private static final int BEAT_PERIOD = 36;

    private static boolean wasActive;
    private static long onsetTime = Long.MIN_VALUE;
    private static long lastLurch = Long.MIN_VALUE;
    private static long nextBeat;
    private static long nextWhisper;
    private static double lastHorizontalSpeed;
    private static final RandomSource RANDOM = RandomSource.create();

    private ShimmerClientEffects() {
    }

    public static boolean isActive() {
        return wasActive;
    }

    public static long onsetTime() {
        return onsetTime;
    }

    public static long lastLurch() {
        return lastLurch;
    }

    public static int beatPeriod() {
        return BEAT_PERIOD;
    }

    public static long beatOrigin() {
        return nextBeat;
    }

    public static void tick(Minecraft mc) {
        CalmShimmerOverlay.tick(mc);
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            wasActive = false;
            return;
        }
        long now = mc.level.getGameTime();
        MobEffectInstance effect = player.getEffect(ModMobEffects.holder(ModMobEffects.SHIMMER));
        boolean active = effect != null;
        if (active && !wasActive) {
            onsetTime = now;
            nextBeat = now + 20;
            nextWhisper = now + 50 + RANDOM.nextInt(60);
        }
        if (active) {
            if (now >= nextBeat) {
                // faster heart for a while after each lurch
                boolean racing = now - lastLurch < 80;
                play(mc, ModSounds.SHIMMER_HEARTBEAT.get(), 0.9F, racing ? 1.12F : 1.0F);
                nextBeat = now + (racing ? 26 : BEAT_PERIOD);
            }
            if (now >= nextWhisper) {
                play(mc, ModSounds.SHIMMER_WHISPERS.get(), 0.8F, 0.85F + RANDOM.nextFloat() * 0.3F);
                nextWhisper = now + 140 + RANDOM.nextInt(160);
            }
            Vec3 motion = player.getDeltaMovement();
            double speed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            if (speed > 0.45 && lastHorizontalSpeed < 0.32) {
                lastLurch = now;
            }
            lastHorizontalSpeed = speed;
        }
        wasActive = active;
        auraParticles(mc, player);
    }

    private static void play(Minecraft mc, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        LocalPlayer p = mc.player;
        mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    private static void auraParticles(Minecraft mc, LocalPlayer self) {
        Level level = mc.level;
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            if (!ShimmerMobEffect.isShimmering(living)) {
                if (CalmShimmerMobEffect.isCalmShimmering(living) && !(living == self && firstPerson)
                        && living.distanceToSqr(self) < 48.0 * 48.0) {
                    calmParticles(level, living);
                }
                continue;
            }
            if (living == self && firstPerson) {
                continue;
            }
            if (living.distanceToSqr(self) > 48.0 * 48.0) {
                continue;
            }
            double w = living.getBbWidth();
            double h = living.getBbHeight();
            if (RANDOM.nextFloat() < 0.7F) {
                level.addParticle(ParticleTypes.REVERSE_PORTAL,
                        living.getX() + (RANDOM.nextDouble() - 0.5) * w * 1.6, living.getY() + RANDOM.nextDouble() * h,
                        living.getZ() + (RANDOM.nextDouble() - 0.5) * w * 1.6, 0.0, 0.04, 0.0);
            }
            int color = ShimmerBurstEntity.PALETTE[RANDOM.nextInt(ShimmerBurstEntity.PALETTE.length)];
            level.addParticle(new DustParticleOptions(color, 1.1F),
                    living.getX() + (RANDOM.nextDouble() - 0.5) * w * 2.0, living.getY() + RANDOM.nextDouble() * h * 1.1,
                    living.getZ() + (RANDOM.nextDouble() - 0.5) * w * 2.0, 0.0, 0.0, 0.0);
        }
    }

    private static final int[] CALM_COLORS = {0x99B4FD, 0x749BEA, 0xE6E4FB, 0xEDFBFB, 0x66B0F5};

    /** Calm shimmer: a slow, sparse drift of pale motes, no portal smoke. */
    private static void calmParticles(Level level, LivingEntity living) {
        if (RANDOM.nextFloat() > 0.45F) {
            return;
        }
        double w = living.getBbWidth();
        double h = living.getBbHeight();
        int color = CALM_COLORS[RANDOM.nextInt(CALM_COLORS.length)];
        level.addParticle(new DustParticleOptions(color, 0.8F),
                living.getX() + (RANDOM.nextDouble() - 0.5) * w * 1.8, living.getY() + RANDOM.nextDouble() * h,
                living.getZ() + (RANDOM.nextDouble() - 0.5) * w * 1.8, 0.0, 0.0, 0.0);
        if (RANDOM.nextFloat() < 0.12F) {
            level.addParticle(ParticleTypes.END_ROD,
                    living.getX() + (RANDOM.nextDouble() - 0.5) * w * 1.4, living.getY() + RANDOM.nextDouble() * h,
                    living.getZ() + (RANDOM.nextDouble() - 0.5) * w * 1.4, 0.0, 0.015, 0.0);
        }
    }
}
