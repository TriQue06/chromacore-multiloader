package net.trique.chromacore.entity;

/**
 * Shared timing of the Celestine Wand spell, in ticks since the spell entity was created.
 * The music (150 BPM, one beat = 8 ticks) is cut to these numbers, so change them together.
 *
 * <pre>
 *   0 ..  64  AWAKEN   giant circle-less rune veil appears on the ground, turns slowly, fades out
 *  64 .. 152  SURGE    huge circle rune bursts in above the caster and spins very fast;
 *                      rune rings appear above (crown) and on the ground (root), counter-rotating
 * 152         RELEASE  everything collapses
 * 152 .. 256  SERENITY calm outro: soft rune afterglow and floating blue particles
 * </pre>
 */
public final class CelestineSpellTimeline {

    public static final int SURGE = 64;
    public static final int RELEASE = 152;
    public static final int END = 256;

    /** Heights of the rune planes above the cast position, in blocks. */
    public static final float VEIL_Y = 0.06F;
    public static final float ROOT_Y = 0.09F;
    public static final float AFTERGLOW_Y = 0.12F;
    public static final float CIRCLE_Y = 2.75F;
    public static final float CROWN_Y = 6.0F;

    /** Full diameters of the rune planes, in blocks. */
    public static final float VEIL_SIZE = 22.0F;
    public static final float CIRCLE_SIZE = 34.0F;
    public static final float CROWN_SIZE = 20.0F;
    public static final float ROOT_SIZE = 26.0F;

    /** Arm spiral / channel time of the wand before the spell is cast. */
    public static final int CHANNEL_TICKS = 32;
    public static final int COOLDOWN_TICKS = 300;

    private CelestineSpellTimeline() {
    }

    // ------------------------------------------------------------------ easing helpers

    public static float clamp01(float x) {
        return x < 0.0F ? 0.0F : (x > 1.0F ? 1.0F : x);
    }

    public static float progress(float a, float from, float to) {
        return clamp01((a - from) / (to - from));
    }

    public static float smoothstep(float from, float to, float a) {
        float x = progress(a, from, to);
        return x * x * (3.0F - 2.0F * x);
    }

    public static float easeOutBack(float x, float overshoot) {
        float c3 = overshoot + 1.0F;
        float t = x - 1.0F;
        return 1.0F + c3 * t * t * t + overshoot * t * t;
    }

    public static float easeInBack(float x, float overshoot) {
        return (overshoot + 1.0F) * x * x * x - overshoot * x * x;
    }

    public static float easeOutCubic(float x) {
        float t = 1.0F - x;
        return 1.0F - t * t * t;
    }

    // ------------------------------------------------------------------ rotation (degrees)

    /** Circle spin: 360 deg/s at the surge, accelerating to 840 deg/s at the release and beyond. */
    public static float circleAngle(float a) {
        float s = Math.max(0.0F, a - SURGE);
        float span = RELEASE - SURGE;
        float w0 = 18.0F;
        float w1 = 42.0F;
        if (s <= span) {
            return w0 * s + (w1 - w0) / (2.0F * span) * s * s;
        }
        float atRelease = w0 * span + (w1 - w0) / 2.0F * span;
        float over = s - span;
        return atRelease + w1 * over + 3.0F * over * over;
    }

    /** Crown (+) and root (-) turn against each other and speed up before the release. */
    public static float ringAngle(float a, float start, float direction) {
        float s = Math.max(0.0F, a - start);
        float ramp = Math.max(0.0F, a - 120.0F);
        return direction * (12.0F * s + 0.12F * ramp * ramp);
    }
}
