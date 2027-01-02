package net.trique.strangerdepths.client.shimmer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.trique.strangerdepths.item.ShimmerDoseTooltip;

public record ShimmerDoseBar(ShimmerDoseTooltip data) implements ClientTooltipComponent {
    @Override public int getHeight(Font font) { return 12; }
    @Override public int getWidth(Font font) { return 62; }
    @Override public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        for (int i = 0; i < 3; i++) {
            int left = x + i * 21;
            graphics.fill(left, y + 1, left + 19, y + 9, 0xFF403348);
            if (i < data.remaining()) {
                graphics.fill(left + 1, y + 2, left + 18, y + 8, 0xFFB54FDC);
                graphics.fill(left + 1, y + 2, left + 18, y + 4, 0xFFE09AFF);
            }
        }
    }
}
