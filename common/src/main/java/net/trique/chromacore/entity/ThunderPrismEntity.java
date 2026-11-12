package net.trique.chromacore.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModItems;

import java.util.List;
import java.util.UUID;

public class ThunderPrismEntity extends Entity implements ItemSupplier {

    private int life;
    private Player owner;
    private UUID ownerId;

    private double originX, originZ, targetY;
    private double angle;
    private boolean spinning = false;

    public ThunderPrismEntity(EntityType<? extends ThunderPrismEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public ThunderPrismEntity(Level level, double x, double y, double z, Player owner) {
        this(ModEntities.THUNDER_PRISM.get(), level);
        this.setPos(x, y, z);
        this.owner = owner;
        this.ownerId = owner.getUUID();
    }

    @Override
    public void tick() {
        super.tick();
        life++;

        if (life == 1) {
            originX = getX();
            originZ = getZ();
            targetY = getY() + 4.5;
            if (!level().isClientSide())
                playSound(SoundEvents.ENCHANTMENT_TABLE_USE, 0.9F, 0.7F);
        }

        if (owner == null && ownerId != null && level() instanceof ServerLevel sl) {
            Entity e = sl.getEntity(ownerId);
            if (e instanceof Player p) owner = p;
        }

        double dy = getY() < targetY ? 0.08 : 0.0;
        double speed = getY() < targetY ? 0.35 : 1.0;
        angle += speed;
        double radius = getY() < targetY ? 0.8 : 1.0;

        double desiredX = originX + Math.cos(angle) * radius;
        double desiredZ = originZ + Math.sin(angle) * radius;
        double dx = (desiredX - getX()) * 0.45;
        double dz = (desiredZ - getZ()) * 0.45;

        setDeltaMovement(dx, dy, dz);
        if (!level().isClientSide()) move(MoverType.SELF, getDeltaMovement());

        spinning = (life >= 40 && life < 100);
        if (spinning) setYRot(getYRot() + 25);

        if (level() instanceof ServerLevel server) {
            int count = spinning ? 36 : 16;
            server.sendParticles(
                    ParticleTypes.ENCHANT, getX(), getY(), getZ(),
                    count, 0.6, 0.6, 0.6, 0.05
            );
            server.sendParticles(
                    ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(),
                    count / 2, 0.5, 0.5, 0.5, 0.01
            );
        }

        if (!level().isClientSide() && life < 100 && life % 18 == 0) {
            playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.6F,
                    0.9F + level().getRandom().nextFloat() * 0.2F);
        }

        if (life == 100 && !level().isClientSide())
            triggerEffect();

        if (life > 120 && !level().isClientSide())
            discard();
    }

    private void triggerEffect() {
        AABB area = getBoundingBox().inflate(16);
        List<LivingEntity> list = level().getEntitiesOfClass(
                LivingEntity.class, area,
                e -> e.isAlive() && !isAlly(e)
        );

        for (LivingEntity target : list) {
            for (int i = 0; i < 3; i++) {
                LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level(), EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.snapTo(target.getX(), target.getY(), target.getZ());
                    level().addFreshEntity(bolt);
                }
            }
        }

        playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 1.0F);
    }

    private boolean isAlly(LivingEntity e) {
        if (e == owner) return true;
        if (owner != null && owner.isAlliedTo(e)) return true;
        if (e instanceof TamableAnimal t && owner != null && t.isOwnedBy(owner)) return true;
        if (e instanceof AbstractHorse h && owner != null &&
                h.isTamed() && h.getOwnerReference() != null && h.getOwnerReference().matches(owner)) return true;

        return e instanceof IronGolem || e instanceof SnowGolem;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        ownerId = input.read("Owner", UUIDUtil.CODEC).orElse(ownerId);
        originX = input.getDoubleOr("OX", 0.0);
        originZ = input.getDoubleOr("OZ", 0.0);
        targetY = input.getDoubleOr("TY", 0.0);
        angle = input.getDoubleOr("Ang", 0.0);
        life = input.getIntOr("Life", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (ownerId != null) output.store("Owner", UUIDUtil.CODEC, ownerId);
        output.putDouble("OX", originX);
        output.putDouble("OZ", originZ);
        output.putDouble("TY", targetY);
        output.putDouble("Ang", angle);
        output.putInt("Life", life);
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.THUNDER_PRISM.get());
    }
}
