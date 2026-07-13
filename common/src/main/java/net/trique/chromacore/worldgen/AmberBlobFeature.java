package net.trique.chromacore.worldgen;

import com.mojang.serialization.Codec;
import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class AmberBlobFeature extends Feature<AmberBlobConfiguration> {

    public AmberBlobFeature(Codec<AmberBlobConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<AmberBlobConfiguration> context) {

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        AmberBlobConfiguration config = context.config();

        if (!level.isEmptyBlock(origin) || !hasSolidNeighbor(level, origin)) {
            return false;
        }

        Block amberBlock = ModBlocks.AMBER_BLOCK.get();
        level.setBlock(origin, amberBlock.defaultBlockState(), 2);

        int radius = config.radius();
        for (int i = 0; i < config.tries(); i++) {
            BlockPos placePos = origin.offset(
                    random.nextInt(radius) - random.nextInt(radius),
                    random.nextInt(radius) - random.nextInt(radius),
                    random.nextInt(radius) - random.nextInt(radius));

            if (!level.getBlockState(placePos).isAir()) {
                continue;
            }

            int neighbours = 0;
            for (Direction direction : Direction.values()) {
                if (level.getBlockState(placePos.relative(direction)).is(amberBlock)) {
                    neighbours++;
                }

                if (neighbours > 1) {
                    break;
                }
            }

            if (neighbours == 1) {
                level.setBlock(placePos, amberBlock.defaultBlockState(), 2);
            }
        }

        return true;
    }

    private static boolean hasSolidNeighbor(WorldGenLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(BlockTags.BASE_STONE_OVERWORLD)) {
                return true;
            }
        }

        return false;
    }
}
