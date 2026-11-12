package net.trique.chromacore.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.trique.chromacore.block.BurstingClusterBlock;
import org.jspecify.annotations.Nullable;

/**
 * Large Gravitium / Large Nyxite: the End counterpart of Mythic Chasms' Large Citrine. A round
 * footprint of solid {@code column} blocks, tallest in the middle and falling off towards the rim,
 * every column tipped with a burst-ready (on-crystal) {@code cluster}: always on the centre, by
 * chance elsewhere.
 *
 * {@code hanging=false} grows up from the island's top surface; {@code hanging=true} looks for the
 * underside of the island below the origin and grows down into the void. {@code radius=1} is the
 * citrine-sized 3x3 formation; larger radii build the extra-large ones.
 */
public record LargeGravitiumFeature(BlockState column, BlockState cluster, boolean hanging, int radius, IntProvider centerHeight,
                                    float innerClusterChance, float outerClusterChance) implements Feature {

    public static final MapCodec<LargeGravitiumFeature> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BlockState.CODEC.fieldOf("column").forGetter(LargeGravitiumFeature::column),
            BlockState.CODEC.fieldOf("cluster").forGetter(LargeGravitiumFeature::cluster),
            Codec.BOOL.fieldOf("hanging").forGetter(LargeGravitiumFeature::hanging),
            Codec.intRange(1, 8).fieldOf("radius").forGetter(LargeGravitiumFeature::radius),
            IntProviders.codec(1, 48).fieldOf("center_height").forGetter(LargeGravitiumFeature::centerHeight),
            Codec.floatRange(0.0F, 1.0F).fieldOf("inner_cluster_chance").forGetter(LargeGravitiumFeature::innerClusterChance),
            Codec.floatRange(0.0F, 1.0F).fieldOf("outer_cluster_chance").forGetter(LargeGravitiumFeature::outerClusterChance)
    ).apply(i, LargeGravitiumFeature::new));

    /** How far below the surface the underside of an island is looked for. */
    private static final int UNDERSIDE_SEARCH = 96;
    /** How far up/down each column may shift to find its own footing on uneven ground. */
    private static final int FOOTING_SEARCH = 6;
    /** Shapes the fall-off from the centre: edges ~63% and corners ~39% of the centre on a 3x3. */
    private static final double FALLOFF = 1.43;

    @Override
    public MapCodec<LargeGravitiumFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        Direction dir = this.hanging ? Direction.DOWN : Direction.UP;
        BlockPos base = this.hanging ? findUnderside(level, origin) : origin;
        if (base == null || !hasFooting(level, base, dir)) {
            return false;
        }

        int center = this.centerHeight.sample(random);
        BlockState column = this.column;
        if (column.hasProperty(RotatedPillarBlock.AXIS)) {
            column = column.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        BlockState cluster = this.cluster;
        if (cluster.hasProperty(BurstingClusterBlock.FACING)) {
            cluster = cluster.setValue(BurstingClusterBlock.FACING, dir);
        }
        if (cluster.hasProperty(BurstingClusterBlock.WATERLOGGED)) {
            cluster = cluster.setValue(BurstingClusterBlock.WATERLOGGED, false);
        }
        if (cluster.hasProperty(BurstingClusterBlock.ON_CRYSTAL)) {
            cluster = cluster.setValue(BurstingClusterBlock.ON_CRYSTAL, true);
        }

        boolean placed = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -this.radius; dx <= this.radius; dx++) {
            for (int dz = -this.radius; dz <= this.radius; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > this.radius + 0.5) {
                    continue;
                }
                boolean isCenter = dx == 0 && dz == 0;
                double t = distance / (this.radius + 1);
                int height = (int) Math.round(center * (1.0 - Math.pow(t, FALLOFF)));
                if (!isCenter && random.nextFloat() < 0.35F) {
                    height--;
                }
                if (height <= 0) {
                    continue;
                }

                BlockPos start = isCenter ? base : findFooting(level, base.offset(dx, 0, dz), dir);
                if (start == null) {
                    continue;
                }

                pos.set(start);
                int built = 0;
                for (int i = 0; i < height && level.getBlockState(pos).isAir(); i++) {
                    level.setBlock(pos, column, 2);
                    built++;
                    pos.move(dir);
                }
                if (built == 0) {
                    continue;
                }
                placed = true;

                float clusterChance = isCenter ? 1.0F : t <= 0.5 ? this.innerClusterChance : this.outerClusterChance;
                if (random.nextFloat() < clusterChance && level.getBlockState(pos).isAir() && cluster.canSurvive(level, pos)) {
                    level.setBlock(pos, cluster, 2);
                }
            }
        }
        return placed;
    }

    /** First air cell under the island the origin column belongs to, with the island right above it. */
    private static @Nullable BlockPos findUnderside(WorldGenLevel level, BlockPos origin) {
        BlockPos.MutableBlockPos probe = origin.mutable().move(Direction.DOWN);
        int minY = level.getMinY();
        for (int i = 0; i < UNDERSIDE_SEARCH && probe.getY() > minY; i++) {
            if (level.getBlockState(probe).isAir() && !level.getBlockState(probe.above()).isAir()) {
                return probe.immutable();
            }
            probe.move(Direction.DOWN);
        }
        return null;
    }

    /** Nearest air cell to {@code near} (same column) whose neighbour against {@code dir} is sturdy ground. */
    private static @Nullable BlockPos findFooting(WorldGenLevel level, BlockPos near, Direction dir) {
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int offset = 0; offset <= FOOTING_SEARCH; offset++) {
            for (int sign : offset == 0 ? new int[]{1} : new int[]{1, -1}) {
                probe.set(near.getX(), near.getY() + offset * sign, near.getZ());
                if (hasFooting(level, probe, dir)) {
                    return probe.immutable();
                }
            }
        }
        return null;
    }

    private static boolean hasFooting(WorldGenLevel level, BlockPos pos, Direction dir) {
        if (!level.getBlockState(pos).isAir()) {
            return false;
        }
        BlockPos groundPos = pos.relative(dir.getOpposite());
        return level.getBlockState(groundPos).isFaceSturdy(level, groundPos, dir);
    }
}
