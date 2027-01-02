package net.trique.strangerdepths.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.trique.strangerdepths.registry.ModBlocks;

public class ScorchingVinesPlantBlock extends GrowingPlantBodyBlock {

    private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

    public ScorchingVinesPlantBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false);
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) ModBlocks.SCORCHING_VINES.get();
    }

    /** Hangs only from scorchstone (or from more of itself). */
    @Override
    protected boolean canAttachTo(BlockState state) {
        return ScorchstoneBlock.supportsScorchingPlants(state)
                || state.is(ModBlocks.SCORCHING_VINES.get()) || state.is(ModBlocks.SCORCHING_VINES_PLANT.get());
    }
}
