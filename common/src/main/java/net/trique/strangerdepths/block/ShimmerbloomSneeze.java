package net.trique.strangerdepths.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.trique.strangerdepths.registry.ModMobEffects;
import net.trique.strangerdepths.registry.ModSounds;

/**
 * The shimmerbloom sneeze, shared by the bloom, the fan and the wall fan.
 * Every 10-20 seconds (re-rolled each time) the plant sneezes: a puff sound, a light flash (level 7)
 * with an emissive texture for a moment, a cloud of its own blue/white dust, and everyone inside the
 * 3x3x3 cube centred on it gets Calm Shimmer for 5 seconds.
 * Runs on scheduled ticks; worldgen schedules the first one, and a random tick restarts the cycle
 * for plants generated before the sneeze existed.
 */
public final class ShimmerbloomSneeze {

    public static final BooleanProperty SNEEZING = BooleanProperty.create("sneezing");

    public static final int IDLE_LIGHT = 5;
    public static final int SNEEZE_LIGHT = 7;
    /** How long the flash and the emissive texture last. */
    private static final int SNEEZE_TICKS = 8;
    private static final int MIN_DELAY = 200;
    private static final int MAX_DELAY = 400;
    private static final int CALM_DURATION = 100;

    /** Shimmerbloom texture palette, darkest to lightest. */
    private static final int[] PALETTE = {0x2E44CA, 0x5976D6, 0x749BEA, 0x66B0F5, 0x99B4FD, 0xD9D3F7, 0xE6E4FB, 0xEDFBFB};

    private ShimmerbloomSneeze() {
    }

    public static int lightLevel(BlockState state) {
        return state.hasProperty(SNEEZING) && state.getValue(SNEEZING) ? SNEEZE_LIGHT : IDLE_LIGHT;
    }

    public static int nextDelay(RandomSource random) {
        return MIN_DELAY + random.nextInt(MAX_DELAY - MIN_DELAY + 1);
    }

    /** First sneeze after placement. */
    public static void onPlace(Block block, BlockState state, Level level, BlockPos pos, BlockState oldState) {
        if (!level.isClientSide() && !oldState.is(block)) {
            level.scheduleTick(pos, block, nextDelay(level.getRandom()));
        }
    }

    /** Restarts the cycle for plants that have no tick pending (e.g. generated before this feature). */
    public static void randomTick(Block block, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, block)) {
            level.scheduleTick(pos, block, nextDelay(random));
        }
    }

    public static void tick(Block block, BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(SNEEZING)) {
            level.setBlock(pos, state.setValue(SNEEZING, false), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, block, nextDelay(random));
            return;
        }
        level.setBlock(pos, state.setValue(SNEEZING, true), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, block, SNEEZE_TICKS);
        sneeze(level, pos, random);
    }

    private static void sneeze(ServerLevel level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.45;
        double z = pos.getZ() + 0.5;
        level.playSound(null, x, y, z, ModSounds.SHIMMERBLOOM_SNEEZE.get(), SoundSource.BLOCKS,
                1.0F, 0.9F + random.nextFloat() * 0.25F);

        // the puff: a burst of dust in the bloom's own colours, a few bright motes drifting up
        for (int i = 0; i < 5; i++) {
            int color = Util.getRandom(PALETTE, random);
            level.sendParticles(new DustParticleOptions(color, 0.9F + random.nextFloat() * 0.8F),
                    x, y, z, 6, 0.45, 0.35, 0.45, 0.02);
        }
        level.sendParticles(new DustColorTransitionOptions(PALETTE[1], PALETTE[7], 1.4F), x, y + 0.1, z, 10, 0.6, 0.4, 0.6, 0.02);
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.1, z, 4, 0.3, 0.25, 0.3, 0.035);
        level.sendParticles(ParticleTypes.GLOW, x, y, z, 6, 0.7, 0.5, 0.7, 0.0);

        AABB cube = new AABB(pos).inflate(1.0);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, cube, e -> e.isAlive() && !e.isSpectator())) {
            entity.addEffect(new MobEffectInstance(ModMobEffects.holder(ModMobEffects.CALM_SHIMMER), CALM_DURATION, 0));
        }
    }
}
