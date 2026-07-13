package net.trique.chromacore.block;

import com.mojang.serialization.MapCodec;
import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShimmeringVinesPlantBlock extends GrowingPlantBodyBlock {

    public static final MapCodec<ShimmeringVinesPlantBlock> CODEC = simpleCodec(ShimmeringVinesPlantBlock::new);
    private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

    public ShimmeringVinesPlantBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false);
    }

    @Override
    public MapCodec<ShimmeringVinesPlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) ModBlocks.SHIMMERING_VINES.get();
    }
}
