package net.trique.strangerdepths.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Base of the short-lived spell effects: they have no physics, cannot be hit or picked, and are never saved.
 * <p>
 * The age comes from the synced start time instead of a local counter, so a player who comes into range
 * mid-spell sees the animation at the right point instead of from the beginning.
 */
public abstract class SpellEntity extends Entity {

    private static final EntityDataAccessor<Long> START_TIME = SynchedEntityData.defineId(SpellEntity.class, EntityDataSerializers.LONG);

    protected SpellEntity(EntityType<? extends SpellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START_TIME, -1L);
    }

    /** Starts the spell now. Call it before the entity is added to the level. */
    protected void startSpell() {
        this.startSpell(0);
    }

    /** Starts the spell as if it had begun {@code age} ticks ago. */
    protected void startSpell(int age) {
        // never below zero, which means "not started"
        this.entityData.set(START_TIME, Math.max(0L, this.level().getGameTime() - age));
    }

    /** Ticks since the spell began (with the partial tick for smooth rendering). */
    public float getSpellAge(float partialTicks) {
        long start = this.entityData.get(START_TIME);
        if (start < 0L) {
            return this.tickCount + partialTicks;
        }
        return (float) (this.level().getGameTime() - start) + partialTicks;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.entityData.get(START_TIME) < 0L) {
            // not cast by an item or block (e.g. /summon)
            this.startSpell();
        }
    }

    /** One of the four brighter colours of a six-colour, dark to bright spell palette. */
    static int brightColor(int[] palette, RandomSource random) {
        return palette[2 + random.nextInt(palette.length - 2)];
    }

    /** A random direction, evenly spread over the sphere. */
    static Vec3 randomDirection(RandomSource random) {
        double y = random.nextDouble() * 2.0 - 1.0;
        double angle = random.nextDouble() * Mth.TWO_PI;
        double horizontal = Math.sqrt(1.0 - y * y);
        return new Vec3(Math.cos(angle) * horizontal, y, Math.sin(angle) * horizontal);
    }

    /** The middle of an entity's body; its position is at its feet. */
    static Vec3 bodyCenter(Entity entity) {
        return entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
