package net.trique.strangerdepths.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.WorldGenLevel;

/**
 * Ceiling vines for a cave biome: finds a ceiling inside the biome, then hangs up to 100 columns
 * around it (1-8 long, sometimes doubled, sometimes a stub). Subclasses only pick the blocks.
 */
public abstract class RoofVinesFeature implements Feature {

    private static final int CEILING_SEARCH_RANGE = 32;

    /** Growing tip of the vine. */
    protected abstract Block headBlock();

    /** Body segment of the vine. */
    protected abstract Block bodyBlock();

    /** Scales the rolled column length; 1 keeps the base lengths. */
    protected float lengthScale() {
        return 1.0F;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        Holder<Biome> requiredBiome = level.getBiome(origin);

        BlockPos ceilingOrigin = findCeilingPosition(level, origin, requiredBiome);
        if (ceilingOrigin == null) {
            return false;
        }

        placeRoofVines(level, random, ceilingOrigin, requiredBiome);
        return true;
    }

    private static BlockPos findCeilingPosition(WorldGenLevel level, BlockPos origin, Holder<Biome> requiredBiome) {

        BlockPos.MutableBlockPos pos = origin.mutable();

        for (int i = 0; i < CEILING_SEARCH_RANGE; i++) {
            if (level.isEmptyBlock(pos) && isValidCeiling(level, pos.above()) && level.getBiome(pos).equals(requiredBiome)) {
                return pos.immutable();
            }

            pos.move(Direction.DOWN);
        }

        return null;
    }

    private void placeRoofVines(LevelAccessor level, RandomSource random, BlockPos origin, Holder<Biome> requiredBiome) {

        BlockPos.MutableBlockPos placePos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < 100; i++) {
            placePos.setWithOffset(origin, random.nextInt(8) - random.nextInt(8), random.nextInt(2) - random.nextInt(7), random.nextInt(8) - random.nextInt(8));
            if (level.isEmptyBlock(placePos) && isValidCeiling(level, placePos.above()) && level.getBiome(placePos).equals(requiredBiome)
                    && this.headBlock().defaultBlockState().canSurvive(level, placePos)) {

                int vineHeight = Mth.nextInt(random, 1, 8);
                if (random.nextInt(6) == 0) {
                    vineHeight *= 2;
                }

                if (random.nextInt(5) == 0) {
                    vineHeight = 1;
                }

                vineHeight = Math.max(1, Math.round(vineHeight * this.lengthScale()));
                placeVinesColumn(level, random, placePos, vineHeight, 17, 25);
            }
        }
    }

    private static boolean isValidCeiling(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && state.isFaceSturdy(level, pos, Direction.DOWN);
    }

    private void placeVinesColumn(
            LevelAccessor level, RandomSource random, BlockPos.MutableBlockPos placePos, int totalHeight, int minAge, int maxAge) {

        for (int height = 0; height <= totalHeight; height++) {
            if (level.isEmptyBlock(placePos)) {
                if (height == totalHeight || !level.isEmptyBlock(placePos.below())) {
                    level.setBlock(
                            placePos, this.headBlock().defaultBlockState().setValue(GrowingPlantHeadBlock.AGE, Mth.nextInt(random, minAge, maxAge)), 2);
                    break;
                }

                level.setBlock(placePos, this.bodyBlock().defaultBlockState(), 2);
            }

            placePos.move(Direction.DOWN);
        }
    }
}
