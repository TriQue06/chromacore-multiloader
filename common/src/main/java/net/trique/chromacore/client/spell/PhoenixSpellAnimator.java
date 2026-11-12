package net.trique.chromacore.client.spell;

import net.minecraft.util.Mth;

import java.util.List;

import static net.trique.chromacore.entity.CelestineSpellTimeline.clamp01;
import static net.trique.chromacore.entity.CelestineSpellTimeline.easeInBack;
import static net.trique.chromacore.entity.CelestineSpellTimeline.easeOutBack;
import static net.trique.chromacore.entity.CelestineSpellTimeline.easeOutCubic;
import static net.trique.chromacore.entity.CelestineSpellTimeline.progress;
import static net.trique.chromacore.entity.CelestineSpellTimeline.smoothstep;
import static net.trique.chromacore.entity.PhoenixSpellTimeline.*;

/**
 * The Phoenix spell's animation as pure functions of its age in ticks, same structure as
 * {@link CelestineSpellAnimator}: the circle where Celestine has its circle, a flame cross (twice the
 * size, half the speed) wherever Celestine has a rune ring. Faster and harder. Every plane is fully opaque
 * (transparent pixels stay transparent); only fade-ins, fade-outs and motion trails use alpha.
 */
public final class PhoenixSpellAnimator {

    public enum Texture { CIRCLE, CROSS }

    public record Layer(Texture texture, float y, float size, float angle, float alpha) {
    }

    private PhoenixSpellAnimator() {
    }

    public static void collect(float a, List<Layer> out) {
        ignite(a, out);
        blaze(a, out);
        embers(a, out);
    }

    // ------------------------------------------------------------------ 0..56: the flame cross unfolds

    private static void ignite(float a, List<Layer> out) {
        if (a >= SURGE) {
            return;
        }
        float fade = smoothstep(38.0F, 54.0F, a);
        float appear = clamp01(a / 4.0F);
        float grow = easeOutBack(progress(a, 0.0F, 12.0F), 1.8F);
        // a fire breathes harder than the celestine veil
        float breathe = 1.0F + 0.035F * Mth.sin(a * 0.9F);

        float echoIn = progress(a, 5.0F, 17.0F);
        if (echoIn > 0.0F) {
            out.add(new Layer(Texture.CROSS, VEIL_Y + 0.3F,
                    RUNE_ECHO_SIZE * CROSS_SCALE * easeOutCubic(echoIn) * (1.0F + 0.1F * fade),
                    CROSS_SPEED * -1.4F * a, 0.8F * echoIn * (1.0F - fade)));
        }
        out.add(new Layer(Texture.CROSS, VEIL_Y,
                RUNE_VEIL_SIZE * CROSS_SCALE * grow * breathe * (1.0F + 0.15F * fade),
                CROSS_SPEED * 2.4F * a, appear * (1.0F - fade)));
    }

    // ------------------------------------------------------------------ 56..152: circle, crown, root

    private static void blaze(float a, List<Layer> out) {
        if (a < SURGE || a >= RELEASE + 12) {
            return;
        }

        float wave = progress(a, SURGE, SURGE + 10.0F);
        if (wave < 1.0F) {
            out.add(new Layer(Texture.CIRCLE, CIRCLE_Y + 0.12F, CIRCLE_SIZE * (1.0F + 1.3F * easeOutCubic(wave)),
                    -circleAngle(a) * 0.3F, 1.0F - wave * wave * wave));
        }

        if (a >= 63.0F) {
            float pop = easeOutBack(progress(a, 63.0F, 72.0F), 2.2F);
            float gone = easeInBack(progress(a, 134.0F, 142.0F), 1.7F);
            float size = RUNE_CROWN_SIZE * CROSS_SCALE * pop * (1.0F - gone);
            if (size > 0.01F) {
                out.add(new Layer(Texture.CROSS, CROWN_Y + 0.3F * Mth.sin(a * 0.2F), size,
                        crossRingAngle(a, 63.0F, -1.0F), 1.0F));
            }
        }
        if (a >= 66.0F) {
            float pop = easeOutBack(progress(a, 66.0F, 75.0F), 2.2F);
            float gone = easeInBack(progress(a, 136.0F, 144.0F), 1.7F);
            float size = RUNE_ROOT_SIZE * CROSS_SCALE * pop * (1.0F - gone);
            if (size > 0.01F) {
                out.add(new Layer(Texture.CROSS, ROOT_Y, size, crossRingAngle(a, 66.0F, 1.0F), 1.0F));
            }
        }

        // the circle: punches in, kicks on every beat, spins ever faster the other way
        float pop = easeOutBack(progress(a, SURGE, SURGE + 7.0F), 2.6F);
        float beatPhase = (a - SURGE) % BEAT;
        float pulse = 1.0F + 0.07F * (float) Math.exp(-beatPhase / 1.6F);
        float collapse = easeInBack(progress(a, RELEASE, RELEASE + 7.0F), 1.9F);
        float size = CIRCLE_SIZE * pop * pulse * (1.0F - collapse);
        if (size > 0.01F) {
            float angle = circleAngle(a);
            for (int k = 4; k >= 1; k--) {
                float lag = 6.0F * k * (0.6F + 0.4F * progress(a, SURGE, RELEASE));
                out.add(new Layer(Texture.CIRCLE, CIRCLE_Y - 0.02F * k, size, angle + lag, 0.5F / (k + 0.4F)));
            }
            out.add(new Layer(Texture.CIRCLE, CIRCLE_Y, size, angle, 1.0F));
        }

        // rebirth shockwaves: the circle, then a cross racing out behind it
        float release = progress(a, RELEASE, RELEASE + 10.0F);
        if (a >= RELEASE && release < 1.0F) {
            out.add(new Layer(Texture.CIRCLE, CIRCLE_Y + 0.12F, 8.0F + 80.0F * easeOutCubic(release),
                    circleAngle(a) * 0.5F, 1.0F - release * release * release));
            out.add(new Layer(Texture.CROSS, 0.2F, 6.0F + 60.0F * easeOutCubic(release),
                    -circleAngle(a) * 0.25F * CROSS_SPEED, 1.0F - release * release * release));
        }
    }

    // ------------------------------------------------------------------ 144..240: ember afterglow

    private static void embers(float a, List<Layer> out) {
        if (a < RELEASE + 4) {
            return;
        }
        float s = a - (RELEASE + 4);
        float alpha = smoothstep(RELEASE + 4, RELEASE + 18, a) * (1.0F - smoothstep(196.0F, END - 2, a));
        if (alpha > 0.0F) {
            float size = (RUNE_AFTERGLOW_SIZE + 5.0F * (s / (END - RELEASE))) * CROSS_SCALE;
            out.add(new Layer(Texture.CROSS, AFTERGLOW_Y, size, CROSS_SPEED * 0.9F * s, alpha));
        }
    }
}
