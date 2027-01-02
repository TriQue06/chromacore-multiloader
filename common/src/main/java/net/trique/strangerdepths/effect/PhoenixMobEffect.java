package net.trique.strangerdepths.effect;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.PhoenixAuraEntity;
import net.trique.strangerdepths.entity.PhoenixRebirthEntity;
import net.trique.strangerdepths.registry.ModMobEffects;
import net.trique.strangerdepths.registry.ModSounds;

/**
 * Phoenix ("Anka"), given by the Phoenix Wand spell. The spot where it is received becomes a backup
 * point. While it lasts a small phoenix spell keeps turning around the bearer (see
 * {@link PhoenixAuraEntity}), and a lethal hit (but not /kill) is cancelled: the bearer is brought back to the backup
 * point with the health they had there, a big flame cross spins up and explodes around them
 * ({@link PhoenixRebirthEntity}), and the effect is used up.
 */
public class PhoenixMobEffect extends MobEffect {

    private static final Map<UUID, SavedState> STATES = new ConcurrentHashMap<>();

    public PhoenixMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF7A00);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        if (entity.level() instanceof ServerLevel level) {
            STATES.put(entity.getUUID(), new SavedState(level.dimension(), entity.position(),
                    entity.getYRot(), entity.getXRot(), entity.getHealth()));
            PhoenixAuraEntity.attach(level, entity);
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        // brings the aura back after a dimension change or a reload
        PhoenixAuraEntity.attach(level, entity);
        return true;
    }

    /** Called before a lethal hit lands. Returns true if the bearer was reborn and the hit must be cancelled. */
    public static boolean tryRevive(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return false;
        }
        SavedState state = STATES.remove(entity.getUUID());
        if (state == null || !entity.hasEffect(ModMobEffects.holder(ModMobEffects.PHOENIX))) {
            return false;
        }

        entity.setHealth(Math.max(1.0F, Math.min(state.health, entity.getMaxHealth())));
        if (level.dimension() == state.dimension) {
            entity.teleportTo(state.pos.x, state.pos.y, state.pos.z);
            entity.setYRot(state.yaw);
            entity.setXRot(state.pitch);
        }
        entity.setDeltaMovement(Vec3.ZERO);
        entity.resetFallDistance();
        entity.clearFire();
        entity.removeEffect(ModMobEffects.holder(ModMobEffects.PHOENIX));

        Vec3 pos = entity.position();
        level.playSound(null, pos.x, pos.y, pos.z, ModSounds.PHOENIX_REVIVE.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
        PhoenixRebirthEntity.spawn(level, pos, entity.getYRot());
        return true;
    }

    private record SavedState(ResourceKey<Level> dimension, Vec3 pos, float yaw, float pitch, float health) {
    }
}
