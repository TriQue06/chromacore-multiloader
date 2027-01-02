package net.trique.strangerdepths.client.spell;

import java.util.List;
import net.minecraft.util.Mth;
import net.trique.strangerdepths.util.Easing;

import static net.trique.strangerdepths.entity.CelestineSpellTimeline.*;

/**
 * The spell's animation, as pure functions of its age in ticks. Each visible rune plane is a
 * {@link Layer}: which texture, height, diameter, turn angle and opacity. Layers are emitted in
 * draw order (trails and echoes before the plane they belong to).
 */
public final class CelestineSpellAnimator {

    public enum Texture { CIRCLE, RUNES }

    public record Layer(Texture texture, float y, float size, float angle, float alpha) {
    }

    private CelestineSpellAnimator() {
    }

    public static void collect(float a, List<Layer> out) {
        awaken(a, out);
        surge(a, out);
        serenity(a, out);
    }

    // ------------------------------------------------------------------ 0..64: the rune veil

    private static void awaken(float a, List<Layer> out) {
        if (a >= SURGE) {
            return;
        }
        float fade = Easing.smoothstep(44.0F, 62.0F, a);
        float appear = Mth.clamp(a / 5.0F, 0.0F, 1.0F);
        float grow = Easing.outBack(Easing.progress(a, 0.0F, 14.0F), 1.6F);
        float breathe = 1.0F + 0.02F * Mth.sin(a * 0.35F);

        // faint, larger echo turning the other way, a little above the veil
        float echoIn = Easing.progress(a, 6.0F, 20.0F);
        if (echoIn > 0.0F) {
            out.add(new Layer(Texture.RUNES, VEIL_Y + 0.3F, 30.0F * Easing.outCubic(echoIn) * (1.0F + 0.1F * fade),
                    -1.0F * a, 0.35F * echoIn * (1.0F - fade)));
        }
        // the veil itself: grows in, turns slowly, then dies out while drifting outward
        out.add(new Layer(Texture.RUNES, VEIL_Y, VEIL_SIZE * grow * breathe * (1.0F + 0.15F * fade),
                1.6F * a, appear * (1.0F - fade)));
    }

    // ------------------------------------------------------------------ 64..160: circle, crown, root

    private static void surge(float a, List<Layer> out) {
        if (a < SURGE || a >= RELEASE + 12) {
            return;
        }

        // shockwave of the circle bursting in
        float wave = Easing.progress(a, SURGE, SURGE + 12.0F);
        if (wave < 1.0F) {
            out.add(new Layer(Texture.CIRCLE, CIRCLE_Y + 0.12F, CIRCLE_SIZE * (1.0F + 1.1F * Easing.outCubic(wave)),
                    -circleAngle(a) * 0.25F, 0.8F * (1.0F - wave)));
        }

        // crown above the circle
        if (a >= 72.0F) {
            float pop = Easing.outBack(Easing.progress(a, 72.0F, 82.0F), 2.0F);
            float out1 = Easing.inBack(Easing.progress(a, 146.0F, 154.0F), 1.7F);
            float size = CROWN_SIZE * pop * (1.0F - out1);
            if (size > 0.01F) {
                out.add(new Layer(Texture.RUNES, CROWN_Y + 0.25F * Mth.sin(a * 0.12F), size, ringAngle(a, 72.0F, 1.0F), 1.0F));
            }
        }
        // root on the ground
        if (a >= 76.0F) {
            float pop = Easing.outBack(Easing.progress(a, 76.0F, 86.0F), 2.0F);
            float out1 = Easing.inBack(Easing.progress(a, 148.0F, 156.0F), 1.7F);
            float size = ROOT_SIZE * pop * (1.0F - out1);
            if (size > 0.01F) {
                out.add(new Layer(Texture.RUNES, ROOT_Y, size, ringAngle(a, 76.0F, -1.0F), 1.0F));
            }
        }

        // the main circle: pops in with overshoot, pulses on every music beat, spins ever faster
        float pop = Easing.outBack(Easing.progress(a, SURGE, SURGE + 9.0F), 2.2F);
        float beatPhase = (a - SURGE) % 8.0F;
        float pulse = 1.0F + 0.045F * (float) Math.exp(-beatPhase / 2.0F);
        float collapse = Easing.inBack(Easing.progress(a, RELEASE, RELEASE + 8.0F), 1.7F);
        float size = CIRCLE_SIZE * pop * pulse * (1.0F - collapse);
        if (size > 0.01F) {
            float angle = circleAngle(a);
            // motion-blur trails, slightly below, lagging behind the spin
            for (int k = 3; k >= 1; k--) {
                float lag = 7.0F * k * (0.6F + 0.4F * Easing.progress(a, SURGE, RELEASE));
                out.add(new Layer(Texture.CIRCLE, CIRCLE_Y - 0.02F * k, size, angle - lag, 0.55F / (k + 0.4F)));
            }
            out.add(new Layer(Texture.CIRCLE, CIRCLE_Y, size, angle, 1.0F));
        }

        // release shockwave
        float release = Easing.progress(a, RELEASE, RELEASE + 12.0F);
        if (a >= RELEASE && release < 1.0F) {
            out.add(new Layer(Texture.CIRCLE, CIRCLE_Y + 0.12F, 8.0F + 72.0F * Easing.outCubic(release),
                    circleAngle(a) * 0.5F, 0.9F * (1.0F - release)));
        }
    }

    // ------------------------------------------------------------------ 156..256: afterglow

    private static void serenity(float a, List<Layer> out) {
        if (a < RELEASE + 4) {
            return;
        }
        float s = a - (RELEASE + 4);
        float alpha = 0.55F * Easing.smoothstep(RELEASE + 4, RELEASE + 20, a) * (1.0F - Easing.smoothstep(210.0F, END - 2, a));
        if (alpha > 0.0F) {
            out.add(new Layer(Texture.RUNES, AFTERGLOW_Y, 14.0F + 5.0F * (s / (END - RELEASE)), 0.6F * s, alpha));
        }
    }
}
