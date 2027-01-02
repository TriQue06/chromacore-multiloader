package net.trique.strangerdepths.block;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.NetherVines;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.trique.strangerdepths.registry.ModBlocks;

public class ScorchingVinesBlock extends GrowingPlantHeadBlock {

    private static final VoxelShape SHAPE = Block.column(8.0, 9.0, 16.0);

    public ScorchingVinesBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.1);
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return NetherVines.getBlocksToGrowWhenBonemealed(random);
    }

    @Override
    protected Block getBodyBlock() {
        return ModBlocks.SCORCHING_VINES_PLANT.get();
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return NetherVines.isValidGrowthState(state);
    }

    /** Hangs only from scorchstone (or from more of itself). */
    @Override
    protected boolean canAttachTo(BlockState state) {
        return ScorchstoneBlock.supportsScorchingPlants(state)
                || state.is(ModBlocks.SCORCHING_VINES.get()) || state.is(ModBlocks.SCORCHING_VINES_PLANT.get());
    }
}
