package net.trique.strangerdepths.client.spell;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.client.Vignette;
import net.trique.strangerdepths.entity.CelestineFieldEntity;

/**
 * While the camera is inside a celestine field, the whole view is washed in celestine blue with a
 * deeper blue vignette that slowly breathes. It fades in over the last block and a half as you cross
 * the surface, and out as the field bursts.
 */
public final class CelestineFieldOverlay {

    private static final int WASH = 0x1A68D2;
    private static final int EDGE = 0x102C9C;
    /** Blocks over which the tint fades in when crossing the surface. */
    private static final float SURFACE_FADE = 1.5F;

    private CelestineFieldOverlay() {
    }

    public static void render(GuiGraphicsExtractor gg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        float strength = 0.0F;
        AABB around = new AABB(eye, eye).inflate(CelestineFieldEntity.MAX_RADIUS * 1.4);
        for (CelestineFieldEntity field : mc.level.getEntitiesOfClass(CelestineFieldEntity.class, around)) {
            float age = field.getSpellAge(partial);
            float radius = CelestineFieldEntity.radius(Math.min(age, CelestineFieldEntity.BURST_TICK));
            float depth = radius - (float) eye.distanceTo(field.position());
            float s = Mth.clamp(depth / SURFACE_FADE, 0.0F, 1.0F);
            if (age > CelestineFieldEntity.BURST_TICK) {
                s *= 1.0F - Mth.clamp((age - CelestineFieldEntity.BURST_TICK) / CelestineFieldEntity.BURST_ANIM_TICKS, 0.0F, 1.0F);
            }
            strength = Math.max(strength, s);
        }
        if (strength <= 0.0F) {
            return;
        }
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        float breathe = 0.85F + 0.15F * Mth.sin((mc.level.getGameTime() + partial) * 0.12F);
        gg.fill(0, 0, w, h, ARGB.color(Math.round(strength * 0.24F * 255), WASH));
        Vignette.render(gg, w, h, EDGE, strength * 0.5F * breathe, 14, 36);
    }
}
