package net.trique.strangerdepths.entity;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.trique.strangerdepths.registry.ModEntities;
import net.trique.strangerdepths.registry.ModMobEffects;

/**
 * The small phoenix spell that keeps turning around someone while they carry Phoenix.
 * The server keeps it on its host and removes it when the effect ends; the renderer draws it
 * at the host's interpolated position, so it never lags behind (also seen by the host in first person).
 */
public class PhoenixAuraEntity extends SpellEntity {

    private static final EntityDataAccessor<Integer> HOST_ID =
            SynchedEntityData.defineId(PhoenixAuraEntity.class, EntityDataSerializers.INT);

    private static final Map<UUID, PhoenixAuraEntity> AURAS = new ConcurrentHashMap<>();

    public PhoenixAuraEntity(EntityType<? extends PhoenixAuraEntity> type, Level level) {
        super(type, level);
    }

    /** Gives the host an aura unless it already has a live one. */
    public static void attach(ServerLevel level, LivingEntity host) {
        PhoenixAuraEntity existing = AURAS.get(host.getUUID());
        if (existing != null && !existing.isRemoved() && existing.level() == level) {
            return;
        }
        PhoenixAuraEntity aura = new PhoenixAuraEntity(ModEntities.PHOENIX_AURA.get(), level);
        aura.snapTo(host.getX(), host.getY(), host.getZ(), host.getYRot(), 0.0F);
        aura.entityData.set(HOST_ID, host.getId());
        aura.startSpell();
        level.addFreshEntity(aura);
        AURAS.put(host.getUUID(), aura);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HOST_ID, -1);
    }

    public LivingEntity getHost() {
        return this.level().getEntity(this.entityData.get(HOST_ID)) instanceof LivingEntity living ? living : null;
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity host = this.getHost();
        if (this.level() instanceof ServerLevel) {
            if (host == null || !host.isAlive() || !host.hasEffect(ModMobEffects.holder(ModMobEffects.PHOENIX))) {
                this.discard();
                return;
            }
            this.setPos(host.getX(), host.getY(), host.getZ());
        } else if (host != null) {
            this.embers(host);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        AURAS.values().remove(this);
    }

    private void embers(LivingEntity host) {
        RandomSource random = this.random;
        float age = this.getSpellAge(0.0F);
        double r = Math.max(1.1, host.getBbWidth() * 2.0);
        // two sparks riding the spinning rim
        double spin = Math.toRadians(age * -9.0F);
        for (int k = 0; k < 2; k++) {
            double a = spin + k * Math.PI;
            if (random.nextFloat() < 0.6F) {
                int color = PhoenixSpellEntity.PALETTE[2 + random.nextInt(4)];
                this.level().addParticle(new DustParticleOptions(color, 0.9F),
                        host.getX() + Math.cos(a) * r, host.getY() + host.getBbHeight() * 0.5, host.getZ() + Math.sin(a) * r,
                        0.0, 0.0, 0.0);
            }
        }
        if (random.nextFloat() < 0.25F) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double d = random.nextDouble() * r;
            this.level().addParticle(ParticleTypes.SMALL_FLAME, host.getX() + Math.cos(a) * d, host.getY() + 0.1,
                    host.getZ() + Math.sin(a) * d, 0.0, 0.03, 0.0);
        }
    }
}
