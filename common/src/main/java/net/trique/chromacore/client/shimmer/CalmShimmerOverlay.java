package net.trique.chromacore.client.shimmer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.trique.chromacore.registry.ModMobEffects;

/**
 * Calm shimmer on the drinker's own screen: a soft wash that breathes back and forth between pale
 * blue and white, with a slightly stronger glow at the edges. Eases in and out instead of popping.
 */
public final class CalmShimmerOverlay {

    private static float strength;
    private static float previousStrength;

    private CalmShimmerOverlay() {
    }

    /** Client tick: ease the overlay toward on/off. */
    public static void tick(Minecraft mc) {
        previousStrength = strength;
        LocalPlayer player = mc.player;
        boolean active = player != null && player.hasEffect(ModMobEffects.holder(ModMobEffects.CALM_SHIMMER));
        float target = active ? 1.0F : 0.0F;
        if (active) {
            var effect = player.getEffect(ModMobEffects.holder(ModMobEffects.CALM_SHIMMER));
            if (effect != null && !effect.isInfiniteDuration()) {
                target = Mth.clamp(effect.getDuration() / 15.0F, 0.0F, 1.0F);
            }
        }
        strength += (target - strength) * (target > strength ? 0.25F : 0.15F);
        if (strength < 0.002F) {
            strength = 0.0F;
        }
    }

    public static void render(GuiGraphicsExtractor gg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || (strength <= 0.0F && previousStrength <= 0.0F)) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float s = Mth.lerp(partial, previousStrength, strength);
        if (s <= 0.0F) {
            return;
        }
        float t = mc.level.getGameTime() + partial;
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();

        // blue <-> white, back and forth
        float swing = 0.5F + 0.5F * Mth.sin(t * 0.11F);
        int r = Math.round(Mth.lerp(swing, 120, 240));
        int g = Math.round(Mth.lerp(swing, 170, 246));
        int b = 255;
        float breathe = 0.5F + 0.5F * Mth.sin(t * 0.07F + 1.3F);
        float wash = s * (0.08F + 0.07F * breathe);
        gg.fill(0, 0, w, h, ARGB.color(Math.round(wash * 255), r, g, b));

        // brighter glow toward the edges
        int steps = 10;
        int thickness = Math.max(2, Math.min(w, h) / 36);
        float edge = s * (0.16F + 0.1F * breathe);
        for (int k = 0; k < steps; k++) {
            float f = 1.0F - k / (float) steps;
            int a = Math.round(Mth.clamp(edge * f * f, 0.0F, 1.0F) * 255);
            if (a <= 0) {
                continue;
            }
            int color = ARGB.color(a, r, g, b);
            int o = k * thickness;
            int i = o + thickness;
            gg.fill(o, o, w - o, i, color);
            gg.fill(o, h - i, w - o, h - o, color);
            gg.fill(o, i, i, h - i, color);
            gg.fill(w - i, i, w - o, h - i, color);
        }
    }
}
