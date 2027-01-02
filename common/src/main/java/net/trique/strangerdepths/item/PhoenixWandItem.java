package net.trique.strangerdepths.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.PhoenixSpellEntity;
import net.trique.strangerdepths.registry.ModItems;
import net.trique.strangerdepths.registry.ModSounds;

/** Gives Phoenix to the caster and every friend around, for one Phoenixtone. */
public class PhoenixWandItem extends WandItem {

    /** Two and a half minutes. */
    private static final int COOLDOWN_TICKS = 20 * 30 * 5;

    public PhoenixWandItem(Properties properties) {
        super(properties, COOLDOWN_TICKS);
    }

    @Override
    protected Item fuel() {
        return ModItems.PHOENIXTONE.get();
    }

    @Override
    protected void cast(ServerLevel level, LivingEntity caster) {
        PhoenixSpellEntity.cast(level, caster);
    }

    @Override
    protected SoundEvent channelSound() {
        return ModSounds.PHOENIX_WAND_CHANNEL.get();
    }

    @Override
    protected void playFailSound(Level level, Player player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    @Override
    protected void tipParticles(Level level, LivingEntity user, Vec3 tip, int ticksUsing) {
        RandomSource random = user.getRandom();
        for (int i = 0; i < 2; i++) {
            int color = Util.getRandom(PhoenixSpellEntity.PALETTE, random);
            level.addParticle(new DustParticleOptions(color, 1.0F), tip.x, tip.y, tip.z, 0.0, 0.0, 0.0);
        }
        if (ticksUsing % 2 == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, tip.x, tip.y, tip.z,
                    (random.nextDouble() - 0.5) * 0.02, 0.02, (random.nextDouble() - 0.5) * 0.02);
        }
    }
}
