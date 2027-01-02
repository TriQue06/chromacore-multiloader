package net.trique.strangerdepths.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.registry.ModItems;
import org.jspecify.annotations.Nullable;

/**
 * Ghost arrow (Ghost Bow / Ghost Arrow): flies straight through blocks, hits the first entity in its path,
 * and if it has hit nothing after {@link #MAX_LIFETIME_TICKS} it bursts in a small explosion that
 * hurts entities but never blocks. Never sticks, never drops, can't be picked up.
 */
public class GhostArrowEntity extends AbstractArrow {

    private static final int MAX_LIFETIME_TICKS = 20 * 3;
    private static final float EXPLOSION_POWER = 1.0F;
    private static final String LIFETIME_TAG = "GhostLifetime";

    private int lifetime;

    public GhostArrowEntity(EntityType<? extends GhostArrowEntity> type, Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
    }

    public GhostArrowEntity(EntityType<? extends GhostArrowEntity> type, LivingEntity owner, Level level, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(type, owner, level, pickupItemStack, firedFromWeapon);
        this.pickup = Pickup.DISALLOWED;
    }

    public GhostArrowEntity(EntityType<? extends GhostArrowEntity> type, double x, double y, double z, Level level, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(type, x, y, z, level, pickupItemStack, firedFromWeapon);
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    public void tick() {
        // Entity's own per-tick work (fluid state, fire, falling out of the world, portals).
        // tickCount is already advanced by the level before tick(), so it must not be touched here.
        this.baseTick();
        if (this.isRemoved()) {
            return;
        }

        Vec3 motion = this.getDeltaMovement();
        if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
            this.setYRot((float) (Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG));
            this.setXRot((float) (Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }

        if (this.isInWaterOrRain() || this.level().getBlockState(this.blockPosition()).is(Blocks.POWDER_SNOW)) {
            this.clearFire();
        }

        // a ghost never lands: it passes through blocks and only looks for entities
        this.setInGround(false);
        this.inGroundTime = 0;

        Vec3 start = this.position();
        EntityHitResult entityHit = this.findHitEntity(start, start.add(motion));
        if (entityHit != null) {
            this.onHit(entityHit);
            this.needsSync = true;
            if (this.isRemoved()) {
                return;
            }
        }

        motion = this.getDeltaMovement();
        double dx = motion.x;
        double dy = motion.y;
        double dz = motion.z;

        if (this.isCritArrow()) {
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(ParticleTypes.CRIT,
                        this.getX() + dx * i / 4.0, this.getY() + dy * i / 4.0, this.getZ() + dz * i / 4.0, -dx, -dy + 0.2, -dz);
            }
        }

        double nx = this.getX() + dx;
        double ny = this.getY() + dy;
        double nz = this.getZ() + dz;

        this.setYRot((float) (Mth.atan2(dx, dz) * Mth.RAD_TO_DEG));
        this.setXRot((float) (Mth.atan2(dy, motion.horizontalDistance()) * Mth.RAD_TO_DEG));
        this.setXRot(lerpRotation(this.xRotO, this.getXRot()));
        this.setYRot(lerpRotation(this.yRotO, this.getYRot()));

        float friction = 0.99F;
        if (this.isInWater()) {
            for (int j = 0; j < 4; j++) {
                this.level().addParticle(ParticleTypes.BUBBLE, nx - dx * 0.25, ny - dy * 0.25, nz - dz * 0.25, dx, dy, dz);
            }
            friction = this.getWaterInertia();
        }

        this.setDeltaMovement(motion.scale(friction));
        this.applyGravity();
        this.setPos(nx, ny, nz);
        this.applyEffectsFromBlocks();

        if (!this.level().isClientSide() && ++this.lifetime >= MAX_LIFETIME_TICKS) {
            this.burst();
        }
    }

    /** Lifetime over without a hit: a small explosion that hurts entities (never the shooter) but no blocks. */
    private void burst() {
        Entity owner = this.getOwner();
        Entity source = owner != null ? owner : this;
        this.level().explode(source, this.getX(), this.getY(), this.getZ(), EXPLOSION_POWER, ExplosionInteraction.NONE);
        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        ItemStack weapon = this.getWeaponItem();
        if (target instanceof Mob && weapon != null && weapon.is(ModItems.GHOST_BOW.get())
                && this.level() instanceof ServerLevel server) {
            YashariumSpellEntity.spawnGhostWave(server, target.getBoundingBox().getCenter(), Mob.class);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        // passes through blocks
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        // never picked up (Pickup.DISALLOWED), but the stack is saved with the arrow and must not be empty
        return new ItemStack(ModItems.GHOST_ARROW.get());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(LIFETIME_TAG, this.lifetime);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.lifetime = input.getIntOr(LIFETIME_TAG, 0);
        this.pickup = Pickup.DISALLOWED;
    }
}
