package net.trique.chromacore.item;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.trique.chromacore.registry.ModItems;
import net.trique.chromacore.entity.CelestineSpellTimeline;

/**
 * The path the wand tip draws while channelling: one full 360 degree loop whose radius swells and
 * collapses back to the start point (a spiral out and back in), with a counter-rotating triple
 * epicycle on top so the line is a rosette rather than a plain circle.
 *
 * Shared by the Celestine, Phoenix and Yasharium wands: the third-person arm pose, the first-person hand
 * transform and the tip particles.
 * Units are abstract (about radians of arm swing); x = right, y = up.
 */
public final class CelestineWandSpiral {

    private static final float MAIN_RADIUS = 0.55F;
    private static final float EPICYCLE_RADIUS = 0.16F;

    private CelestineWandSpiral() {
    }

    /** 0..1 progress of the channel from ticks spent using the wand. */
    public static float progress(float ticksUsing) {
        return Mth.clamp(ticksUsing / CelestineSpellTimeline.CHANNEL_TICKS, 0.0F, 1.0F);
    }

    /** Envelope: 0 at start and end, 1 halfway. */
    public static float envelope(float p) {
        return Mth.sin(p * Mth.PI);
    }

    public static float x(float p) {
        float e = envelope(p);
        float theta = p * Mth.TWO_PI - Mth.HALF_PI;
        return MAIN_RADIUS * e * Mth.cos(theta) + EPICYCLE_RADIUS * e * Mth.cos(-3.0F * p * Mth.TWO_PI);
    }

    public static float y(float p) {
        float e = envelope(p);
        float theta = p * Mth.TWO_PI - Mth.HALF_PI;
        return MAIN_RADIUS * e * Mth.sin(theta) + EPICYCLE_RADIUS * e * Mth.sin(-3.0F * p * Mth.TWO_PI);
    }

    /** Smooth raise of the arm over the first few ticks. */
    public static float blendIn(float ticksUsing) {
        return Mth.clamp(ticksUsing / 3.0F, 0.0F, 1.0F);
    }

    /** Wands whose channel draws this spiral. */
    public static boolean isSpiralWand(ItemStack stack) {
        return stack.is(ModItems.CELESTINE_WAND.get()) || stack.is(ModItems.PHOENIX_WAND.get()) || stack.is(ModItems.YASHARIUM_WAND.get());
    }
}
