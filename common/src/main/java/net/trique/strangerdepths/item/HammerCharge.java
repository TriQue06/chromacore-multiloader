package net.trique.strangerdepths.item;

import net.minecraft.util.Mth;

/**
 * How the Celestine Hammer moves while it charges: quickly raised over the shoulder, then drawn further back until the
 * charge is full, trembling more and more. This is the third-person arm pose; the wielder sees it drawn like a bow.
 */
public final class HammerCharge {

    private static final float RAISE_TICKS = 7.0F;

    private HammerCharge() {
    }

    /** 0..1: how far the hammer is raised, easing in and out. */
    public static float raise(float ticksUsing) {
        return Mth.smoothstep(Mth.clamp(ticksUsing / RAISE_TICKS, 0.0F, 1.0F));
    }

    /** 0..1: how far the raised hammer is drawn back, slowing down towards the full charge. */
    public static float draw(float ticksUsing) {
        float rest = 1.0F - Mth.clamp((ticksUsing - RAISE_TICKS) / (CelestineHammerItem.CHARGE_TICKS - RAISE_TICKS), 0.0F, 1.0F);
        return 1.0F - rest * rest;
    }

    /** -1..1: the strain of holding the charge, none at first and strongest when it is full. */
    public static float tremble(float ticksUsing) {
        float charge = Mth.clamp(ticksUsing / CelestineHammerItem.CHARGE_TICKS, 0.0F, 1.0F);
        return Mth.sin(ticksUsing * 2.6F) * charge * charge;
    }
}
