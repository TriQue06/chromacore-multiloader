package net.trique.chromacore.worldgen;

import com.mojang.serialization.Codec;
import net.trique.chromacore.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.Column.Range;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class LargeAmberFeature extends Feature<LargeDripstoneConfiguration> {

    public LargeAmberFeature(Codec<LargeDripstoneConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<LargeDripstoneConfiguration> context) {

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        LargeDripstoneConfiguration config = context.config();
        RandomSource random = context.random();

        if (!isEmptyOrWater(level, origin)) {
            return false;
        }

        Block baseBlock = Blocks.RESIN_BLOCK;

        Optional<Column> column = Column.scan(
                level, origin, config.floorToCeilingSearchRange,
                LargeAmberFeature::isEmptyOrWater,
                state -> isBase(state, baseBlock, config) || state.is(Blocks.LAVA));

        if (column.isEmpty() || !(column.get() instanceof Range columnRange)) {
            return false;
        }

        if (columnRange.height() < 4) {
            return false;
        }

        int maxColumnRadiusBasedOnColumnHeight = (int) (columnRange.height() * config.maxColumnRadiusToCaveHeightRatio);
        int maxColumnRadius = Mth.clamp(maxColumnRadiusBasedOnColumnHeight, config.columnRadius.minInclusive(), config.columnRadius.maxInclusive());
        int radius = Mth.randomBetweenInclusive(random, config.columnRadius.minInclusive(), maxColumnRadius);

        LargeCrystal stalactite = makeCrystal(origin.atY(columnRange.ceiling() - 1), false, random, radius, config.stalactiteBluntness, config.heightScale, baseBlock);
        LargeCrystal stalagmite = makeCrystal(origin.atY(columnRange.floor() + 1), true, random, radius, config.stalagmiteBluntness, config.heightScale, baseBlock);

        WindOffsetter wind;
        if (stalactite.isSuitableForWind(config) && stalagmite.isSuitableForWind(config)) {
            wind = new WindOffsetter(origin.getY(), random, config.windSpeed, 16 - radius);
        } else {
            wind = WindOffsetter.noWind();
        }

        boolean stalactiteEmbedded = stalactite.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(level, wind);
        boolean stalagmiteEmbedded = stalagmite.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(level, wind);

        if (stalactiteEmbedded) {
            stalactite.placeBlocks(level, random, wind);
        }

        if (stalagmiteEmbedded) {
            stalagmite.placeBlocks(level, random, wind);
        }

        if (stalactiteEmbedded) {
            stalactite.decorateWithClusters(level, random, wind);
        }

        if (stalagmiteEmbedded) {
            stalagmite.decorateWithClusters(level, random, wind);
        }

        return true;
    }

    private static LargeCrystal makeCrystal(BlockPos root, boolean pointingUp, RandomSource random, int radius, FloatProvider bluntness, FloatProvider heightScale, Block baseBlock) {
        return new LargeCrystal(root, pointingUp, radius, bluntness.sample(random), heightScale.sample(random), baseBlock);
    }

    private static boolean isBase(net.minecraft.world.level.block.state.BlockState state, Block baseBlock, LargeDripstoneConfiguration config) {
        return state.is(baseBlock) || state.is(config.replaceableBlocks);
    }

    private static boolean isEmptyOrWater(net.minecraft.world.level.block.state.BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    private static boolean isEmptyOrWater(WorldGenLevel level, BlockPos pos) {
        return level.isStateAtPosition(pos, LargeAmberFeature::isEmptyOrWater);
    }

    private static boolean isEmptyOrWaterOrLava(net.minecraft.world.level.block.state.BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }

    private static boolean isEmptyOrWaterOrLava(WorldGenLevel level, BlockPos pos) {
        return level.isStateAtPosition(pos, LargeAmberFeature::isEmptyOrWaterOrLava);
    }

    private static double getCrystalHeight(double xzDistanceFromCenter, double radius, double scale, double bluntness) {
        if (xzDistanceFromCenter < bluntness) {
            xzDistanceFromCenter = bluntness;
        }

        double r = xzDistanceFromCenter / radius * 0.384;
        double part1 = 0.75 * Math.pow(r, 1.3333333333333333);
        double part2 = Math.pow(r, 0.6666666666666666);
        double part3 = 0.3333333333333333 * Math.log(r);
        double heightRelativeToMaxRadius = scale * (part1 - part2 - part3);
        heightRelativeToMaxRadius = Math.max(heightRelativeToMaxRadius, 0.0);
        return heightRelativeToMaxRadius / 0.384 * radius;
    }

    private static boolean isCircleMostlyEmbeddedInStone(WorldGenLevel level, BlockPos center, int xzRadius) {

        if (isEmptyOrWaterOrLava(level, center)) {
            return false;
        }

        float angleIncrement = 6.0F / xzRadius;

        for (float angle = 0.0F; angle < (float) (Math.PI * 2); angle += angleIncrement) {
            int dx = (int) (Mth.cos(angle) * xzRadius);
            int dz = (int) (Mth.sin(angle) * xzRadius);
            if (isEmptyOrWaterOrLava(level, center.offset(dx, 0, dz))) {
                return false;
            }
        }

        return true;
    }

    private static void tryDecorateWithCluster(WorldGenLevel level, RandomSource random, BlockPos anchorPos) {

        if (random.nextFloat() < 0.25f) {
            BlockPos below = anchorPos.below();
            if (level.getBlockState(below).isAir()) {
                level.setBlock(below, ModBlocks.AMBER_CLUSTER.get().defaultBlockState()
                        .setValue(AmethystClusterBlock.FACING, Direction.DOWN)
                        .setValue(AmethystClusterBlock.WATERLOGGED, false), 2);
            }
        }

        if (random.nextFloat() < 0.25f) {
            BlockPos above = anchorPos.above();
            if (level.getBlockState(above).isAir()) {
                level.setBlock(above, ModBlocks.AMBER_CLUSTER.get().defaultBlockState()
                        .setValue(AmethystClusterBlock.FACING, Direction.UP)
                        .setValue(AmethystClusterBlock.WATERLOGGED, false), 2);
            }
        }
    }

    private static final class LargeCrystal {

        private BlockPos root;
        private final boolean pointingUp;
        private int radius;
        private final double bluntness;
        private final double scale;
        private final Block baseBlock;

        private LargeCrystal(BlockPos root, boolean pointingUp, int radius, double bluntness, double scale, Block baseBlock) {
            this.root = root;
            this.pointingUp = pointingUp;
            this.radius = radius;
            this.bluntness = bluntness;
            this.scale = scale;
            this.baseBlock = baseBlock;
        }

        private int getHeight() {
            return getHeightAtRadius(0.0F);
        }

        private int getHeightAtRadius(float checkRadius) {
            return (int) getCrystalHeight(checkRadius, this.radius, this.scale, this.bluntness);
        }

        private boolean moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(WorldGenLevel level, WindOffsetter wind) {
            while (this.radius > 1) {
                BlockPos.MutableBlockPos newRoot = this.root.mutable();
                int maxTries = Math.min(10, getHeight());

                for (int i = 0; i < maxTries; i++) {
                    if (level.getBlockState(newRoot).is(Blocks.LAVA)) {
                        return false;
                    }

                    if (isCircleMostlyEmbeddedInStone(level, wind.offset(newRoot), this.radius)) {
                        this.root = newRoot;
                        return true;
                    }

                    newRoot.move(this.pointingUp ? Direction.DOWN : Direction.UP);
                }

                this.radius /= 2;
            }

            return false;
        }

        private void placeBlocks(WorldGenLevel level, RandomSource random, WindOffsetter wind) {
            for (int dx = -this.radius; dx <= this.radius; dx++) {
                for (int dz = -this.radius; dz <= this.radius; dz++) {

                    float currentRadius = Mth.sqrt(dx * dx + dz * dz);
                    if (currentRadius > this.radius) {
                        continue;
                    }

                    int height = getHeightAtRadius(currentRadius);
                    if (height <= 0) {
                        continue;
                    }

                    if (random.nextFloat() < 0.2) {
                        height = (int) (height * Mth.randomBetween(random, 0.8F, 1.0F));
                    }

                    BlockPos.MutableBlockPos pos = this.root.offset(dx, 0, dz).mutable();
                    boolean hasBeenOutOfStone = false;
                    int maxY = this.pointingUp ? level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, pos.getX(), pos.getZ()) : Integer.MAX_VALUE;

                    for (int i = 0; i < height && pos.getY() < maxY; i++) {
                        BlockPos windAdjustedPos = wind.offset(pos);
                        if (isEmptyOrWaterOrLava(level, windAdjustedPos)) {
                            hasBeenOutOfStone = true;
                            level.setBlock(windAdjustedPos, this.baseBlock.defaultBlockState(), 2);
                        } else if (hasBeenOutOfStone && level.getBlockState(windAdjustedPos).is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)) {
                            break;
                        }

                        pos.move(this.pointingUp ? Direction.UP : Direction.DOWN);
                    }
                }
            }
        }

        private boolean isSuitableForWind(LargeDripstoneConfiguration config) {
            return this.radius >= config.minRadiusForWind && this.bluntness >= config.minBluntnessForWind;
        }

        private void decorateWithClusters(WorldGenLevel level, RandomSource random, WindOffsetter wind) {
            for (int dx = -this.radius; dx <= this.radius; dx++) {
                for (int dz = -this.radius; dz <= this.radius; dz++) {

                    float currentRadius = Mth.sqrt(dx * dx + dz * dz);
                    if (currentRadius > this.radius) {
                        continue;
                    }

                    int height = getHeightAtRadius(currentRadius);
                    if (height <= 0) {
                        continue;
                    }

                    BlockPos.MutableBlockPos pos = this.root.offset(dx, 0, dz).mutable();
                    int maxY = this.pointingUp ? level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, pos.getX(), pos.getZ()) : Integer.MAX_VALUE;

                    for (int i = 0; i < height && pos.getY() < maxY; i++) {
                        BlockPos windAdjustedPos = wind.offset(pos);
                        if (level.getBlockState(windAdjustedPos).is(this.baseBlock)) {
                            tryDecorateWithCluster(level, random, windAdjustedPos);
                        }

                        pos.move(this.pointingUp ? Direction.UP : Direction.DOWN);
                    }
                }
            }
        }
    }

    private static final class WindOffsetter {

        private final int originY;
        private final @Nullable Vec3 windSpeed;
        private final int maxOffset;

        private WindOffsetter(int originY, RandomSource random, FloatProvider windSpeedRange, int maxOffset) {
            this.originY = originY;
            this.maxOffset = maxOffset;
            float speed = windSpeedRange.sample(random);
            float direction = Mth.randomBetween(random, 0.0F, (float) Math.PI);
            this.windSpeed = new Vec3(Mth.cos(direction) * speed, 0.0, Mth.sin(direction) * speed);
        }

        private WindOffsetter() {
            this.originY = 0;
            this.windSpeed = null;
            this.maxOffset = 0;
        }

        private static WindOffsetter noWind() {
            return new WindOffsetter();
        }

        private BlockPos offset(BlockPos pos) {
            if (this.windSpeed == null) {
                return pos;
            }

            int dy = this.originY - pos.getY();
            Vec3 totalWindAdjust = this.windSpeed.scale(dy);
            int dx = Mth.clamp(Mth.floor(totalWindAdjust.x), -this.maxOffset, this.maxOffset);
            int dz = Mth.clamp(Mth.floor(totalWindAdjust.z), -this.maxOffset, this.maxOffset);
            return pos.offset(dx, 0, dz);
        }
    }
}
