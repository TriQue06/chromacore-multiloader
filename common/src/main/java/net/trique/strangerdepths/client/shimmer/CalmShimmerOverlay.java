package net.trique.strangerdepths.client.shimmer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.trique.strangerdepths.client.Vignette;
import net.trique.strangerdepths.registry.ModMobEffects;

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
        Vignette.render(gg, w, h, ARGB.color(r, g, b), s * (0.16F + 0.1F * breathe), 10, 36);
    }
}
