package net.trique.chromacore.block;

import com.mojang.serialization.MapCodec;
import net.trique.chromacore.worldgen.ModConfiguredFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PurpleMushroomBlock extends MushroomBlock {

    public static final MapCodec<MushroomBlock> CODEC = simpleCodec((BlockBehaviour.Properties properties) -> new PurpleMushroomBlock(ModConfiguredFeatures.PURPLE_MUSHROOM_TREE_PLANTED, properties));

    private static final VoxelShape SHAPE = Block.column(6.0, 0.0, 6.0);

    public PurpleMushroomBlock(ResourceKey<ConfiguredFeature<?, ?>> feature, BlockBehaviour.Properties properties) {
        super(feature, properties);
    }

    @Override
    public MapCodec<MushroomBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.isInsideBuildHeight(pos.above());
    }
}
