package net.trique.chromacore.client.spell;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Shared by the phoenix spell, bolt, aura and rebirth renderers. */
public class PhoenixRenderState extends EntityRenderState {
    /** Ticks since the effect started, including partial tick. */
    public float age;
    public float yRot;
    /** Phoenix spell only: ticks since it finished, negative while it runs. */
    public float outro = -1.0F;
    /** Phoenix bolt only: its flight direction (unit length). */
    public float dirX;
    public float dirY = 1.0F;
    public float dirZ;
    /** Aura only: where the host is, relative to the aura entity, and its size. */
    public boolean hasHost;
    public float hostX;
    public float hostY;
    public float hostZ;
    public float hostWidth;
    public float hostHeight;
}
