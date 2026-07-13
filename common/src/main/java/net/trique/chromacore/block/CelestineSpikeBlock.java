package net.trique.chromacore.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class CelestineSpikeBlock extends SpeleothemBlock {

    public static final MapCodec<CelestineSpikeBlock> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(BlockState.CODEC.fieldOf("block_to_grow_on").forGetter(b -> b.blockToGrowOn), propertiesCodec())
                    .apply(i, CelestineSpikeBlock::new));

    private static final int MAX_SEARCH_LENGTH = 11;
    private static final float DRIP_PARTICLE_PROBABILITY_PER_ANIMATE_TICK = 0.12F;
    private static final float WATER_TRANSFER_PROBABILITY_PER_RANDOM_TICK = 0.17578125F;
    private static final float STALAGMITE_FALL_DISTANCE_OFFSET = 2.5F;
    private static final double STALACTITE_DRIP_START_PIXEL = SHAPE_TIP_DOWN.min(Axis.Y);
    private static final VoxelShape REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK = Block.column(4.0, 0.0, 16.0);

    public CelestineSpikeBlock(BlockState blockToGrowOn, Properties properties) {
        super(blockToGrowOn, properties);
    }

    @Override
    public MapCodec<CelestineSpikeBlock> codec() {
        return CODEC;
    }

    @Override
    protected int getStalactiteLandingSound() {
        return 1045;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (state.getValue(TIP_DIRECTION) == Direction.UP && state.getValue(THICKNESS) == SpeleothemThickness.TIP) {
            entity.causeFallDamage(fallDistance + STALAGMITE_FALL_DISTANCE_OFFSET, 2.0F, level.damageSources().stalagmite());
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    protected boolean canGrow(LevelReader level, BlockPos pos) {
        FluidState fluidState = level.getBlockState(pos.above(2)).getFluidState();
        return super.canGrow(level, pos) && fluidState.is(Fluids.WATER) && fluidState.isSource();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (isFreeHangingStalactite(state) && !(random.nextFloat() > DRIP_PARTICLE_PROBABILITY_PER_ANIMATE_TICK)) {
            getWaterAboveStalactite(level, pos, state).ifPresent(waterPos -> spawnDripParticle(level, pos, waterPos));
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        maybeTransferWater(state, level, pos, random.nextFloat());
        super.randomTick(state, level, pos, random);
    }

    private static void maybeTransferWater(BlockState state, ServerLevel level, BlockPos pos, float randomValue) {
        if (!(randomValue > WATER_TRANSFER_PROBABILITY_PER_RANDOM_TICK) && isStalactiteStartPos(state, level, pos)) {
            getWaterAboveStalactite(level, pos, state).ifPresent(waterPos -> {
                BlockPos tipPos = findTip(state, level, pos, MAX_SEARCH_LENGTH, false);
                if (tipPos != null) {
                    BlockPos cauldronPos = findFillableCauldronBelowTip(level, tipPos);
                    if (cauldronPos != null) {
                        level.levelEvent(1504, tipPos, 0);
                        int fallDistance = tipPos.getY() - cauldronPos.getY();
                        int delay = 50 + fallDistance;
                        BlockState cauldronState = level.getBlockState(cauldronPos);
                        level.scheduleTick(cauldronPos, cauldronState.getBlock(), delay);
                    }
                }
            });
        }
    }

    private static Optional<BlockPos> getWaterAboveStalactite(LevelAccessor level, BlockPos stalactitePos, BlockState stalactiteState) {
        if (!isStalactite(stalactiteState)) {
            return Optional.empty();
        }

        return findRootBlock(level, stalactitePos, stalactiteState, MAX_SEARCH_LENGTH).flatMap(rootPos -> {
            BlockPos abovePos = rootPos.above();
            FluidState fluidState = level.getFluidState(abovePos);
            return fluidState.is(Fluids.WATER) ? Optional.of(abovePos) : Optional.empty();
        });
    }

    private static Optional<BlockPos> findRootBlock(LevelAccessor level, BlockPos pos, BlockState state, int maxSearchLength) {
        Direction tipDirection = state.getValue(TIP_DIRECTION);
        BiPredicate<BlockPos, BlockState> pathPredicate = (pathPos, pathState) -> pathState.is(state.getBlock())
                && pathState.getValue(TIP_DIRECTION) == tipDirection;
        return findBlockVertical(level, pos, tipDirection.getOpposite().getAxisDirection(), pathPredicate,
                pathState -> !pathState.is(state.getBlock()), maxSearchLength);
    }

    private static @Nullable BlockPos findFillableCauldronBelowTip(LevelAccessor level, BlockPos stalactiteTipPos) {
        BiPredicate<BlockPos, BlockState> pathPredicate = (pos, state) -> canDripThrough(level, pos, state);
        Predicate<BlockState> targetPredicate = state -> state.getBlock() instanceof LayeredCauldronBlock;
        return findBlockVertical(level, stalactiteTipPos, Direction.DOWN.getAxisDirection(), pathPredicate, targetPredicate, MAX_SEARCH_LENGTH)
                .orElse(null);
    }

    private static boolean canDripThrough(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return true;
        }

        if (state.isSolidRender()) {
            return false;
        }

        if (!state.getFluidState().isEmpty()) {
            return false;
        }

        VoxelShape collisionShape = state.getCollisionShape(level, pos);
        return !Shapes.joinIsNotEmpty(REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK, collisionShape, BooleanOp.AND);
    }

    private static void spawnDripParticle(Level level, BlockPos stalactiteTipPos, BlockPos waterPos) {
        BlockState state = level.getBlockState(stalactiteTipPos);
        Vec3 offset = state.getOffset(stalactiteTipPos);
        double x = stalactiteTipPos.getX() + 0.5 + offset.x;
        double y = stalactiteTipPos.getY() + STALACTITE_DRIP_START_PIXEL - 0.0625;
        double z = stalactiteTipPos.getZ() + 0.5 + offset.z;
        level.addParticle(ParticleTypes.DRIPPING_DRIPSTONE_WATER, x, y, z, 0.0, 0.0, 0.0);
    }
}
