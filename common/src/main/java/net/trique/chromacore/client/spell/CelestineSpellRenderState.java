package net.trique.chromacore.client.spell;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class CelestineSpellRenderState extends EntityRenderState {
    /** Ticks since the spell started, including partial tick. */
    public float spellAge;
    /** Caster's yaw at cast time; the whole rune stage is turned to face it. */
    public float yRot;
}
