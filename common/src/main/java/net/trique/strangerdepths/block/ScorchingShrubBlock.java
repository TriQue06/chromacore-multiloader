package net.trique.strangerdepths.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Scorching Caves ground cover: a low, smouldering shrub; grows only on scorchstone. */
public class ScorchingShrubBlock extends VegetationBlock {

    private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 13.0);

    public ScorchingShrubBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return ScorchstoneBlock.supportsScorchingPlants(state);
    }
}
