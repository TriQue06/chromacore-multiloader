package net.trique.strangerdepths.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.trique.strangerdepths.registry.ModBlocks;

/**
 * Scorchstone, the Scorching Caves' own stone. The scorching plants only grow on it, and bone meal on
 * its top face sprouts scorching shrubs (and now and then a poppy) on the scorchstone around it,
 * the way nylium sprouts nether vegetation.
 */
public class ScorchstoneBlock extends Block implements BonemealableBlock {

    public ScorchstoneBlock(Properties properties) {
        super(properties);
    }

    /** True for the blocks the scorching plants may be placed on / hang from. */
    public static boolean supportsScorchingPlants(BlockState state) {
        return state.is(ModBlocks.SCORCHSTONE.get());
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockState shrub = ModBlocks.SCORCHING_SHRUB.get().defaultBlockState();
        BlockState poppy = ModBlocks.SCORCHING_POPPY.get().defaultBlockState();
        BlockPos.MutableBlockPos ground = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 48; i++) {
            ground.setWithOffset(pos, random.nextInt(7) - 3, random.nextInt(3) - 1, random.nextInt(7) - 3);
            if (!supportsScorchingPlants(level.getBlockState(ground))) {
                continue;
            }
            BlockPos plantPos = ground.above();
            if (!level.getBlockState(plantPos).isAir()) {
                continue;
            }
            BlockState plant = random.nextInt(8) == 0 ? poppy : shrub;
            if (plant.canSurvive(level, plantPos)) {
                level.setBlock(plantPos, plant, Block.UPDATE_ALL);
            }
        }
    }
}
