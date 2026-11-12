package net.trique.chromacore.client.shimmer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.trique.chromacore.registry.ModMobEffects;

/**
 * What shimmer does to the drinker's own screen:
 * a violet vignette that throbs with the heartbeat, a magenta flash at onset, shimmer glyphs
 * flickering at the edges of vision, tear bars when reality glitches (and after every lurch),
 * and a deep purple wash during blackouts. Fades in at onset and out over the last 3 seconds.
 */
public final class ShimmerOverlay {

    private static final int VIGNETTE = 0x2A0A3A;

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
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();

        float fadeIn = ShimmerClientEffects.onsetTime() == Long.MIN_VALUE ? 1.0F : Mth.clamp((now - ShimmerClientEffects.onsetTime()) / 20.0F, 0.0F, 1.0F);
        float fadeOut = effect.isInfiniteDuration() ? 1.0F : Mth.clamp(effect.getDuration() / 60.0F, 0.0F, 1.0F);
        float intensity = Math.min(fadeIn, fadeOut);
        if (!mc.options.getCameraType().isFirstPerson()) {
            intensity *= 0.6F;
        }

        // heartbeat vignette: lub-dub every beat
        int period = ShimmerClientEffects.beatPeriod();
        float phase = (float) Math.floorMod(now - ShimmerClientEffects.beatOrigin(), period);
        float beat = (float) Math.exp(-phase / 3.0F) + 0.7F * (float) Math.exp(-Math.max(0.0F, phase - 5.0F) / 3.0F) * (phase >= 5.0F ? 1.0F : 0.0F);
        vignette(gg, w, h, intensity * (0.22F + 0.2F * beat));

        // onset flash
        long sinceOnset = now - ShimmerClientEffects.onsetTime();
        if (sinceOnset >= 0 && sinceOnset < 16) {
            float a = 0.55F * (1.0F - sinceOnset / 16.0F);
            gg.fill(0, 0, w, h, ARGB.color(Math.round(a * 255), 208, 92, 228));
        }

        // glyphs flickering at the edge of vision
        for (int slot = 0; slot < 4; slot++) {
            long window = now / 7 + slot * 13L;
            int hash = ShimmerGlyphs.hash(window * 2654435761L + slot);
            if (hash % 100 >= 35) {
                continue;
            }
            int glyph = (hash >> 3) % ShimmerGlyphs.COUNT;
            int size = 24 + (hash >> 7) % 33;
            int edge = (hash >> 11) % 4;
            int along = (hash >> 13);
            int x;
            int y;
            switch (edge) {
                case 0 -> { x = along % Math.max(1, w - size); y = (hash >> 17) % Math.max(1, h / 6); }
                case 1 -> { x = along % Math.max(1, w - size); y = h - size - (hash >> 17) % Math.max(1, h / 6); }
                case 2 -> { x = (hash >> 17) % Math.max(1, w / 6); y = along % Math.max(1, h - size); }
                default -> { x = w - size - (hash >> 17) % Math.max(1, w / 6); y = along % Math.max(1, h - size); }
            }
            float flicker = 0.25F + 0.35F * Math.abs(Mth.sin((now + slot * 3) * 1.7F));
            int color = ARGB.white(Mth.clamp(flicker * intensity, 0.0F, 1.0F));
            gg.blit(RenderPipelines.GUI_TEXTURED, ShimmerGlyphs.ATLAS, x, y,
                    (glyph % 4) * 16.0F, (glyph / 4) * 16.0F, size, size, 16, 16, 64, 32, color);
        }

        // reality tears
        boolean lurched = now - ShimmerClientEffects.lastLurch() < 8;
        float glitch = Math.max(lurched ? 1.0F : 0.0F, ShimmerGlyphs.glitch(now, player.getId()));
        if (glitch > 0.0F) {
            int bars = 4 + ShimmerGlyphs.hash(now * 31L) % 4;
            for (int i = 0; i < bars; i++) {
                int hash = ShimmerGlyphs.hash(now * 977L + i * 131L);
                int y = hash % Math.max(1, h);
                int bh = 1 + (hash >> 9) % 6;
                int shift = ((hash >> 13) % 41) - 20;
                int a = Math.round(glitch * intensity * (60 + (hash >> 5) % 60));
                gg.fill(shift, y, w + shift, y + bh, ARGB.color(a, 224, 70, 255));
                gg.fill(-shift, y + bh, w - shift, y + bh + 1, ARGB.color(a, 70, 220, 255));
            }
        }

        // blackout: the purple dark closes in
        if (player.hasEffect(MobEffects.BLINDNESS)) {
            gg.fill(0, 0, w, h, ARGB.color(Math.round(150 * intensity), 20, 0, 34));
        }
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
