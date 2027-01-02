package net.trique.strangerdepths.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/** The soft coloured edge around the screen that the shimmer and celestine field overlays share. */
public final class Vignette {

    private Vignette() {
    }

    /**
     * Nested frames that fade towards the middle.
     *
     * @param rgb      colour of the edge
     * @param alpha    how strong it is at the very edge, from 0 to 1
     * @param frames   how many frames there are
     * @param fraction each frame is this fraction of the screen thick (40: a fortieth)
     */
    public static void render(GuiGraphicsExtractor graphics, int width, int height, int rgb, float alpha, int frames, int fraction) {
        int thickness = Math.max(2, Math.min(width, height) / fraction);
        for (int frame = 0; frame < frames; frame++) {
            float fade = 1.0F - frame / (float) frames;
            int a = Math.round(Mth.clamp(alpha * fade * fade, 0.0F, 1.0F) * 255);
            if (a <= 0) {
                continue;
            }
            int color = ARGB.color(a, rgb);
            int outer = frame * thickness;
            int inner = outer + thickness;
            graphics.fill(outer, outer, width - outer, inner, color);
            graphics.fill(outer, height - inner, width - outer, height - outer, color);
            graphics.fill(outer, inner, inner, height - inner, color);
            graphics.fill(width - inner, inner, width - outer, height - inner, color);
        }
    }
}
