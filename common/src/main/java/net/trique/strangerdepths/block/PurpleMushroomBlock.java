package net.trique.strangerdepths.block;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.trique.strangerdepths.worldgen.ModConfiguredFeatures;

public class PurpleMushroomBlock extends MushroomBlock {

    private static final VoxelShape SHAPE = Block.column(6.0, 0.0, 6.0);

    public PurpleMushroomBlock(ResourceKey<Feature> feature, BlockBehaviour.Properties properties) {
        super(feature, properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return level.isInsideBuildHeight(pos.above());
    }
}
