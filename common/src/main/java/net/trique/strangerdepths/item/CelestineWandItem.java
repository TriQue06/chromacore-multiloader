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
import net.trique.strangerdepths.entity.CelestineSpellEntity;
import net.trique.strangerdepths.registry.ModItems;
import net.trique.strangerdepths.registry.ModSounds;

/** Casts the Celestine spell at the caster's feet, for one Celestine Shard. */
public class CelestineWandItem extends WandItem {

    private static final int COOLDOWN_TICKS = 300;

    public CelestineWandItem(Properties properties) {
        super(properties, COOLDOWN_TICKS);
    }

    @Override
    protected Item fuel() {
        return ModItems.CELESTINE_SHARD.get();
    }

    @Override
    protected void cast(ServerLevel level, LivingEntity caster) {
        CelestineSpellEntity.cast(level, caster);
    }

    @Override
    protected SoundEvent channelSound() {
        return ModSounds.CELESTINE_WAND_CHANNEL.get();
    }

    @Override
    protected void playFailSound(Level level, Player player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 0.8F, 1.6F);
    }

    @Override
    protected void tipParticles(Level level, LivingEntity user, Vec3 tip, int ticksUsing) {
        RandomSource random = user.getRandom();
        for (int i = 0; i < 2; i++) {
            int color = Util.getRandom(CelestineSpellEntity.PALETTE, random);
            level.addParticle(new DustParticleOptions(color, 0.9F), tip.x, tip.y, tip.z, 0.0, 0.0, 0.0);
        }
        if (ticksUsing % 3 == 0) {
            level.addParticle(ParticleTypes.END_ROD, tip.x, tip.y, tip.z,
                    (random.nextDouble() - 0.5) * 0.02, 0.01, (random.nextDouble() - 0.5) * 0.02);
        }
    }
}
