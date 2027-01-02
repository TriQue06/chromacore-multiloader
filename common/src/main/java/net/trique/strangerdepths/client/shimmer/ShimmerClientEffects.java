package net.trique.strangerdepths.client.shimmer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.trique.strangerdepths.effect.CalmShimmerMobEffect;
import net.trique.strangerdepths.registry.ModMobEffects;

/**
 * Client tick for shimmer: remembers when the local player's shimmer began (for the overlay fade)
 * and drifts calm shimmer motes around entities in view.
 * Called from Fabric's END_CLIENT_TICK and NeoForge's ClientTickEvent.Post.
 */
public final class ShimmerClientEffects {

    private static boolean wasActive;
    private static long onsetTime = Long.MIN_VALUE;
    private static final RandomSource RANDOM = RandomSource.create();

    private ShimmerClientEffects() {
    }

    public static long onsetTime() {
        return onsetTime;
    }

    public static void tick(Minecraft mc) {
        CalmShimmerOverlay.tick(mc);
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            wasActive = false;
            return;
        }
        boolean active = player.hasEffect(ModMobEffects.holder(ModMobEffects.SHIMMER));
        if (active && !wasActive) {
            onsetTime = mc.level.getGameTime();
        }
        wasActive = active;
        calmAura(mc, player);
    }

    private static void calmAura(Minecraft mc, LocalPlayer self) {
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof LivingEntity living && CalmShimmerMobEffect.isCalmShimmering(living)
                    && !(living == self && firstPerson) && living.distanceToSqr(self) < 48.0 * 48.0) {
                calmParticles(mc.level, living);
            }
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
