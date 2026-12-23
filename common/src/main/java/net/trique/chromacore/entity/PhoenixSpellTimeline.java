package net.trique.chromacore.entity;

/** Numbers shared by the Phoenix Wand, its spell and the sigils it sends (see {@link PhoenixSpellEntity}). */
public final class PhoenixSpellTimeline {

    /** Friends within this many blocks of the caster get a sigil. */
    public static final float EFFECT_RADIUS = 17.0F;
    /** Phoenix (rebirth) lasts 30 s. */
    public static final int EFFECT_TICKS = 20 * 30;
    /** Holding right click this long casts the spell (the arm draws the spiral meanwhile). */
    public static final int CHANNEL_TICKS = 32;
    /** Cooldown after casting outside creative. */
    public static final int COOLDOWN_TICKS = 20 * 30 * 5;

    private PhoenixSpellTimeline() {
    }
}
