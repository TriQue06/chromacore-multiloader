package net.trique.strangerdepths.worldgen;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.WorldGenLevel;
import net.trique.strangerdepths.registry.ModBlocks;

/** Decorates exposed ore faces only after the complete vanilla vein has been placed. */
public class YashariumOreFeature extends OreFeature {
    public static final MapCodec<OreFeature> CODEC = makeCodec(YashariumOreFeature::new);

    public YashariumOreFeature(List<BlockReplacement> targets, int size, float discardChance) {
        super(targets, size, discardChance);
    }

    @Override
    public MapCodec<OreFeature> codec() {
        return CODEC;
    }

    @Override
    protected boolean doPlace(WorldGenLevel level, RandomSource random, double x0, double x1,
            double z0, double z1, double y0, double y1, int xStart, int yStart, int zStart,
            int sizeXZ, int sizeY) {
        boolean placed = super.doPlace(level, random, x0, x1, z0, z1, y0, y1,
                xStart, yStart, zStart, sizeXZ, sizeY);
        if (!placed) return false;

        GlowLichenBlock lichen = (GlowLichenBlock) ModBlocks.YASHARIUM_LICHEN.get();
        for (BlockPos pos : BlockPos.betweenClosed(xStart, yStart, zStart,
                xStart + sizeXZ, yStart + sizeY, zStart + sizeXZ)) {
            if (level.isOutsideBuildHeight(pos) || !level.ensureCanWrite(pos)) continue;
            BlockState ore = level.getBlockState(pos);
            if (!ore.is(ModBlocks.YASHARIUM_ORE.get())) continue;
            for (Direction direction : Direction.values()) {
                BlockPos adjacent = pos.relative(direction);
                if (level.isOutsideBuildHeight(adjacent) || !level.ensureCanWrite(adjacent)) continue;
                BlockState old = level.getBlockState(adjacent);
                if (!old.isAir() && !old.is(lichen)) continue;
                BlockState state = lichen.getStateForPlacement(old, level, adjacent, direction.getOpposite());
                if (state != null) {
                    level.setBlock(adjacent, state, 2);
                }
            }
        }
        return true;
    }
}
