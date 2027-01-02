package net.trique.strangerdepths.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;

/**
 * Yashar Eye: a big eye that drifts through the Yashar Caves. It never attacks and dies to a single hit, but whoever
 * looks at it is captivated; that part happens on the player's own screen, in {@code client.YasharGaze}.
 */
public class YasharEyeEntity extends PathfinderMob {

    /** Eyes do not spawn closer to each other than this, so that a cave holds a few and not a swarm. */
    private static final double SPAWN_SPACING = 24.0;
    /** One in this many ticks an idle eye picks a new place to drift to. */
    private static final int WANDER_INTERVAL = 10;

    public YasharEyeEntity(EntityType<? extends YasharEyeEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl<>(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.FLYING_SPEED, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    public static boolean checkSpawnRules(EntityType<YasharEyeEntity> type, ServerLevelAccessor level,
                                          EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos).isAir()
                && level.getEntitiesOfClass(YasharEyeEntity.class, new AABB(pos).inflate(SPAWN_SPACING)).isEmpty();
    }

    @Override
    protected void registerGoals() {
        WaterAvoidingRandomFlyingGoal wander = new WaterAvoidingRandomFlyingGoal(this, 1.0);
        wander.setInterval(WANDER_INTERVAL);
        this.goalSelector.addGoal(0, wander);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    /** Slows down as quickly up and down as it does sideways. */
    @Override
    protected boolean omnidirectionalAirMover() {
        return true;
    }

    @Override
    protected void checkFallDamage(double movedY, boolean onGround, BlockState state, BlockPos pos) {
        // it flies
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
        // nor does it push others
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_EYE_DEATH;
    }
}
