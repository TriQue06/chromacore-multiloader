package net.trique.strangerdepths.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.trique.strangerdepths.registry.ModBlocks;

public class GleamingVinesPlantBlock extends GrowingPlantBodyBlock {

    private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

    public GleamingVinesPlantBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false);
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) ModBlocks.GLEAMING_VINES.get();
    }
}
