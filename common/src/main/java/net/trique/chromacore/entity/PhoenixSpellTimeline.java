package net.trique.chromacore.entity;

/**
 * Shared timing of the Phoenix Wand spell, in ticks since the spell entity was created.
 * The music runs at ~171 BPM, one beat = 7 ticks; it is cut to these numbers, so change them together.
 *
 * <pre>
 *   0 ..  56  IGNITE   a giant flame cross unfolds on the ground and turns; a larger echo above it
 *  56 .. 140  BLAZE    the phoenix circle bursts in above the caster and spins hard (the other way
 *                      than Celestine), flame crosses appear above (crown) and on the ground (root)
 * 140         REBIRTH  everything collapses; everyone in the circle gets Phoenix (rebirth) for 30 s
 * 140 .. 240  EMBERS   a fading cross afterglow and rising embers
 * </pre>
 *
 * The flame cross takes the place Celestine's rune ring has: every cross plane is twice the size of
 * the matching rune plane and turns at half its speed.
 */
public final class PhoenixSpellTimeline {

    public static final int BEAT = 7;
    public static final int SURGE = 56;
    public static final int RELEASE = 140;
    public static final int END = 240;

    public static final float VEIL_Y = 0.06F;
    public static final float ROOT_Y = 0.09F;
    public static final float AFTERGLOW_Y = 0.12F;
    public static final float CIRCLE_Y = 2.75F;
    public static final float CROWN_Y = 6.0F;

    /** Diameters of the rune planes a cross replaces; each cross is twice this. */
    public static final float RUNE_VEIL_SIZE = 22.0F;
    public static final float RUNE_ECHO_SIZE = 30.0F;
    public static final float RUNE_CROWN_SIZE = 20.0F;
    public static final float RUNE_ROOT_SIZE = 26.0F;
    public static final float RUNE_AFTERGLOW_SIZE = 14.0F;
    public static final float CROSS_SCALE = 2.0F;
    public static final float CROSS_SPEED = 0.5F;

    public static final float CIRCLE_SIZE = 34.0F;

    /** Phoenix (rebirth) for 30 s to everyone within this horizontal radius at the release. */
    public static final float EFFECT_RADIUS = 17.0F;
    public static final int EFFECT_TICKS = 20 * 30;

    public static final int CHANNEL_TICKS = 32;
    /** Cooldown after a cast in survival (the old Phoenix Charm's). */
    public static final int COOLDOWN_TICKS = 20 * 30 * 5;

    private PhoenixSpellTimeline() {
    }

    // ------------------------------------------------------------------ rotation (degrees)

    /** Circle spin, clockwise seen from above: 480 deg/s at the surge, 1200 deg/s at the release and beyond. */
    public static float circleAngle(float a) {
        float s = Math.max(0.0F, a - SURGE);
        float span = RELEASE - SURGE;
        float w0 = 24.0F;
        float w1 = 60.0F;
        float angle;
        if (s <= span) {
            angle = w0 * s + (w1 - w0) / (2.0F * span) * s * s;
        } else {
            float atRelease = w0 * span + (w1 - w0) / 2.0F * span;
            float over = s - span;
            angle = atRelease + w1 * over + 4.0F * over * over;
        }
        return -angle;
    }

    /** Rune-ring speed a cross is based on; crown (+) and root (-) turn against each other. */
    public static float runeRingAngle(float a, float start, float direction) {
        float s = Math.max(0.0F, a - start);
        float ramp = Math.max(0.0F, a - 105.0F);
        return direction * (16.0F * s + 0.16F * ramp * ramp);
    }

    /** Crown / root cross: half the speed of the rune ring. */
    public static float crossRingAngle(float a, float start, float direction) {
        return CROSS_SPEED * runeRingAngle(a, start, direction);
    }
}
