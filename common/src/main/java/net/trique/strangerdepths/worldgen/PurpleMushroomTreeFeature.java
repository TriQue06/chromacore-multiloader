package net.trique.strangerdepths.worldgen;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.HugeFungusFeature;
import net.minecraft.world.level.WorldGenLevel;
import net.trique.strangerdepths.registry.ModBlocks;

/**
 * A large purple mushroom grown together with its shimmerblooms (the two live in mutualism): the
 * usual huge fungus, then a shimmerbloom fan on a random free side of every stem block, and a few
 * shimmerblooms on the ground around the foot of the stem (not right against its sides).
 */
public final class PurpleMushroomTreeFeature implements Feature {

    public static final PurpleMushroomTreeFeature INSTANCE = new PurpleMushroomTreeFeature();
    public static final MapCodec<PurpleMushroomTreeFeature> CODEC = MapCodec.unit(INSTANCE);

    /** Shimmerblooms placed around the foot of each mushroom. */
    private static final int MIN_BLOOMS = 3;
    private static final int MAX_BLOOMS = 6;
    private static final int BLOOM_ATTEMPTS = 40;
    private static final int BLOOM_REACH = 3;

    private HugeFungusFeature fungus;

    private PurpleMushroomTreeFeature() {
    }

    private HugeFungusFeature fungus() {
        if (this.fungus == null) {
            this.fungus = new HugeFungusFeature(
                    ModBlocks.LEPIDOLITE.get().defaultBlockState(),
                    ModBlocks.PURPLE_MUSHROOM_STEM.get().defaultBlockState(),
                    ModBlocks.PURPLE_MUSHROOM_BLOCK.get().defaultBlockState(),
                    ModBlocks.SHIMMERLIGHT.get().defaultBlockState(),
                    BlockPredicate.matchesBlocks(ModBlocks.SHIMMERBLOOM.get(), ModBlocks.SHIMMERBLOOM_FAN.get(), ModBlocks.PURPLE_MUSHROOM.get()),
                    false);
        }
        return this.fungus;
    }

    @Override
    public MapCodec<PurpleMushroomTreeFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        if (!this.fungus().place(level, chunkGenerator, random, origin)) {
            return false;
        }
        this.fansOnStem(level, random, origin);
        this.bloomsAtFoot(level, random, origin);
        return true;
    }

    private static boolean isStem(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.PURPLE_MUSHROOM_STEM.get());
    }

    /** Every stem block (the 3x3 stem of a huge one too) gets a fan on one random free side. */
    private void fansOnStem(WorldGenLevel level, RandomSource random, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy < 32; dy++) {
                    pos.setWithOffset(origin, dx, dy, dz);
                    if (isStem(level, pos)) {
                        this.fanOnRandomSide(level, random, pos.immutable());
                    }
                }
            }
        }
    }

    private void fanOnRandomSide(WorldGenLevel level, RandomSource random, BlockPos stem) {
        List<Direction> sides = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());
        while (!sides.isEmpty()) {
            Direction side = sides.remove(random.nextInt(sides.size()));
            BlockPos at = stem.relative(side);
            if (!level.isEmptyBlock(at)) {
                continue;
            }
            BlockState fan = ModBlocks.SHIMMERBLOOM_WALL_FAN.get().defaultBlockState()
                    .setValue(BaseCoralWallFanBlock.FACING, side)
                    .setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false);
            if (fan.canSurvive(level, at)) {
                level.setBlock(at, fan, 2);
                level.scheduleTick(at, fan.getBlock(), 1);
                return;
            }
        }
    }

    /** A few shimmerblooms on the ground around the foot, never right against the stem's sides. */
    private void bloomsAtFoot(WorldGenLevel level, RandomSource random, BlockPos origin) {
        BlockState bloom = ModBlocks.SHIMMERBLOOM.get().defaultBlockState().setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false);
        int wanted = MIN_BLOOMS + random.nextInt(MAX_BLOOMS - MIN_BLOOMS + 1);
        int placed = 0;
        for (int i = 0; i < BLOOM_ATTEMPTS && placed < wanted; i++) {
            int dx = random.nextInt(BLOOM_REACH * 2 + 1) - BLOOM_REACH;
            int dz = random.nextInt(BLOOM_REACH * 2 + 1) - BLOOM_REACH;
            // skip the stem itself and the four blocks right against its sides
            if (Math.abs(dx) + Math.abs(dz) <= 1) {
                continue;
            }
            for (int dy = 1; dy >= -2; dy--) {
                BlockPos at = origin.offset(dx, dy, dz);
                if (level.isEmptyBlock(at) && bloom.canSurvive(level, at)) {
                    level.setBlock(at, bloom, 2);
                    level.scheduleTick(at, bloom.getBlock(), 1);
                    placed++;
                    break;
                }
            }
        }
    }
}
