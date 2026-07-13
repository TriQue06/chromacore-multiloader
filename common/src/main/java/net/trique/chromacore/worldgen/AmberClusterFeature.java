package net.trique.chromacore.worldgen;

import com.mojang.serialization.Codec;
import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class AmberClusterFeature extends Feature<NoneFeatureConfiguration> {

    public AmberClusterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {

        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource random = context.random();

        if (!level.getBlockState(pos).isAir()) {
            return false;
        }

        if (random.nextBoolean()) {
            return placeOnFloor(level, pos) || placeOnCeiling(level, pos);
        }

        return placeOnCeiling(level, pos) || placeOnFloor(level, pos);
    }

    private boolean placeOnFloor(WorldGenLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            return false;
        }

        level.setBlock(pos, ModBlocks.AMBER_CLUSTER.get().defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, Direction.UP)
                .setValue(AmethystClusterBlock.WATERLOGGED, false), 3);
        return true;
    }

    private boolean placeOnCeiling(WorldGenLevel level, BlockPos pos) {
        BlockPos above = pos.above();
        if (!level.getBlockState(above).isFaceSturdy(level, above, Direction.DOWN)) {
            return false;
        }

        level.setBlock(pos, ModBlocks.AMBER_CLUSTER.get().defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, Direction.DOWN)
                .setValue(AmethystClusterBlock.WATERLOGGED, false), 3);
        return true;
    }
}
