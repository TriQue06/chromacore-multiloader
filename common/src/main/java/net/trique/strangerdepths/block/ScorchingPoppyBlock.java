package net.trique.strangerdepths.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;

/** Scorching Caves flower. Grows only on scorchstone; its bloom glows. */
public class ScorchingPoppyBlock extends FlowerBlock {

    public ScorchingPoppyBlock(BlockBehaviour.Properties properties) {
        super(MobEffects.FIRE_RESISTANCE, 5.0F, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return ScorchstoneBlock.supportsScorchingPlants(state);
    }
}
