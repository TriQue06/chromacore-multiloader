package net.trique.chromacore.block;

import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShimmeringVinesPlantBlock extends GrowingPlantBodyBlock {

    private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

    public ShimmeringVinesPlantBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false);
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) ModBlocks.SHIMMERING_VINES.get();
    }
}
