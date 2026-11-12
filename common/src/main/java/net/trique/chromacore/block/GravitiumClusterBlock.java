package net.trique.chromacore.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.GravitiumBurstEntity;
import net.trique.chromacore.registry.ModBlocks;
import net.trique.chromacore.registry.ModSounds;

/**
 * Gravitium Cluster. Charged while attached to a Block of Gravitium (see {@link BurstingClusterBlock}).
 *
 * When a charged cluster stops existing (mined, exploded, or knocked off because its block was
 * broken) it bursts: the gravitium spell sprite blooms out of the block to 8 blocks across in half a
 * second, a crystalline pop plays, and every living thing in the 8x8x8 cube around it gets
 * Levitation V for one second.
 */
public class GravitiumClusterBlock extends BurstingClusterBlock {

    /** Half the side of the 8x8x8 levitation cube. */
    private static final double BURST_REACH = 4.0;
    private static final int LEVITATION_TICKS = 20;
    private static final int LEVITATION_AMPLIFIER = 4;

    public GravitiumClusterBlock(float height, float width, Properties properties) {
        super(height, width, properties);
    }

    @Override
    protected boolean isCharger(BlockState support) {
        return support.is(ModBlocks.GRAVITIUM_BLOCK.get());
    }

    @Override
    protected void burst(ServerLevel level, BlockPos pos, BlockState state) {
        Vec3 center = Vec3.atCenterOf(pos);
        GravitiumBurstEntity.spawn(level, center, state.getValue(FACING), GravitiumBurstEntity.Variant.GRAVITIUM);
        level.playSound(null, center.x, center.y, center.z, ModSounds.GRAVITIUM_BURST.get(), SoundSource.BLOCKS,
                1.0F, 0.92F + level.getRandom().nextFloat() * 0.16F);

        AABB area = new AABB(center, center).inflate(BURST_REACH);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, LEVITATION_TICKS, LEVITATION_AMPLIFIER));
        }
    }
}
