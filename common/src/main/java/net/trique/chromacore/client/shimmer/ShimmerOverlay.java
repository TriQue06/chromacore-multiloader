package net.trique.chromacore.client.shimmer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.trique.chromacore.registry.ModMobEffects;

/**
 * While shimmering the drinker sees the world in purple: a steady violet wash with a soft, deeper
 * vignette. It fades in over a second and out over the last three seconds.
 */
public final class ShimmerOverlay {

    private static final int WASH = 0x9A3FD8;
    private static final int VIGNETTE = 0x3A0D5C;

    private ShimmerOverlay() {
    }

    public static void render(GuiGraphicsExtractor gg) {
        CalmShimmerOverlay.render(gg);
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        MobEffectInstance effect = player.getEffect(ModMobEffects.holder(ModMobEffects.SHIMMER));
        if (effect == null) {
            return;
        }
        long now = mc.level.getGameTime();
        float fadeIn = Mth.clamp((now - ShimmerClientEffects.onsetTime()) / 20.0F, 0.0F, 1.0F);
        float fadeOut = effect.isInfiniteDuration() ? 1.0F : Mth.clamp(effect.getDuration() / 60.0F, 0.0F, 1.0F);
        float intensity = Math.min(fadeIn, fadeOut);
        if (intensity <= 0.0F) {
            return;
        }
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        gg.fill(0, 0, w, h, ARGB.color(Math.round(intensity * 0.22F * 255), ARGB.red(WASH), ARGB.green(WASH), ARGB.blue(WASH)));
        vignette(gg, w, h, intensity * 0.45F);
    }

    /** Soft-edged vignette built from nested border frames. */
    private static void vignette(GuiGraphicsExtractor gg, int w, int h, float alpha) {
        int steps = 12;
        int thickness = Math.max(2, Math.min(w, h) / 40);
        for (int k = 0; k < steps; k++) {
            float f = 1.0F - k / (float) steps;
            int a = Math.round(Mth.clamp(alpha * f * f, 0.0F, 1.0F) * 255);
            if (a <= 0) {
                continue;
            }
            int color = (a << 24) | VIGNETTE;
            int o = k * thickness;
            int i = o + thickness;
            gg.fill(o, o, w - o, i, color);
            gg.fill(o, h - i, w - o, h - o, color);
            gg.fill(o, i, i, h - i, color);
            gg.fill(w - i, i, w - o, h - i, color);
        }
    }
}
