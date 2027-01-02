package net.trique.strangerdepths.block;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A Celestine Spike placed on the side of a block, pointing sideways. Only players place these (the Celestine
 * Spike item puts one down when it is used on a block's side); world generation keeps growing the classic
 * vertical {@link CelestineSpikeBlock}s.
 * <p>
 * It works like a lying stalactite: {@link #FACING} is the way the tip points, the block behind it must be
 * sturdy on that face or another spike pointing the same way, and spikes in a row take the same
 * base / middle / frustum / tip thicknesses as a dripstone column, two tips facing each other merging. It never
 * falls or grows. Drops the Celestine Spike item.
 */
public class WallCelestineSpikeBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {

    public static final EnumProperty<SpeleothemThickness> THICKNESS = SpeleothemBlock.THICKNESS;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    /** The vertical spike's shapes laid on their side: width across, then the span along the spike from its support. */
    private static final Map<Direction, Map<SpeleothemThickness, VoxelShape>> SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction tip : Direction.Plane.HORIZONTAL) {
            Map<SpeleothemThickness, VoxelShape> shapes = new EnumMap<>(SpeleothemThickness.class);
            shapes.put(SpeleothemThickness.TIP_MERGE, along(tip, 6.0, 0.0, 16.0));
            shapes.put(SpeleothemThickness.TIP, along(tip, 6.0, 0.0, 11.0));
            shapes.put(SpeleothemThickness.FRUSTUM, along(tip, 8.0, 0.0, 16.0));
            shapes.put(SpeleothemThickness.MIDDLE, along(tip, 10.0, 0.0, 16.0));
            shapes.put(SpeleothemThickness.BASE, along(tip, 12.0, 0.0, 16.0));
            SHAPES.put(tip, shapes);
        }
    }

    public WallCelestineSpikeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(THICKNESS, SpeleothemThickness.TIP)
                .setValue(WATERLOGGED, false));
    }

    /** A box {@code width} wide, from {@code from} to {@code to} pixels out of the support along {@code tip}. */
    private static VoxelShape along(Direction tip, double width, double from, double to) {
        double lo = 8.0 - width / 2.0;
        double hi = 8.0 + width / 2.0;
        return switch (tip) {
            case NORTH -> Block.box(lo, lo, 16.0 - to, hi, hi, 16.0 - from);
            case SOUTH -> Block.box(lo, lo, from, hi, hi, to);
            case EAST -> Block.box(from, lo, lo, to, hi, hi);
            default -> Block.box(16.0 - to, lo, lo, 16.0 - from, hi, hi);
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, THICKNESS, WATERLOGGED);
    }

    /** Pointing away from the clicked side; null when that side cannot hold it. */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction tip = context.getClickedFace();
        if (!tip.getAxis().isHorizontal()) {
            return null;
        }
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!canAttach(level, pos, tip)) {
            return null;
        }
        return this.defaultBlockState()
                .setValue(FACING, tip)
                .setValue(THICKNESS, thickness(level, pos, tip, !context.isSecondaryUseActive()))
                .setValue(WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canAttach(level, pos, state.getValue(FACING));
    }

    /** The block behind (against the tip direction) is sturdy on the facing side, or is a spike pointing the same way. */
    private static boolean canAttach(LevelReader level, BlockPos pos, Direction tip) {
        BlockPos behind = pos.relative(tip.getOpposite());
        BlockState support = level.getBlockState(behind);
        return support.isFaceSturdy(level, behind, tip) || isSpikePointing(support, tip);
    }

    public static boolean isSpikePointing(BlockState state, Direction tip) {
        return state.getBlock() instanceof WallCelestineSpikeBlock && state.getValue(FACING) == tip;
    }

    /** Vanilla dripstone's thickness rules, along the horizontal tip direction. */
    private static SpeleothemThickness thickness(LevelReader level, BlockPos pos, Direction tip, boolean mergeOpposingTips) {
        BlockState inFront = level.getBlockState(pos.relative(tip));
        if (isSpikePointing(inFront, tip.getOpposite())) {
            return mergeOpposingTips || inFront.getValue(THICKNESS) == SpeleothemThickness.TIP_MERGE
                    ? SpeleothemThickness.TIP_MERGE : SpeleothemThickness.TIP;
        }
        if (!isSpikePointing(inFront, tip)) {
            return SpeleothemThickness.TIP;
        }
        SpeleothemThickness front = inFront.getValue(THICKNESS);
        if (front == SpeleothemThickness.TIP || front == SpeleothemThickness.TIP_MERGE) {
            return SpeleothemThickness.FRUSTUM;
        }
        return isSpikePointing(level.getBlockState(pos.relative(tip.getOpposite())), tip)
                ? SpeleothemThickness.MIDDLE : SpeleothemThickness.BASE;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        Direction tip = state.getValue(FACING);
        if (direction.getAxis() != tip.getAxis()) {
            return state;
        }
        if (direction == tip.getOpposite() && !this.canSurvive(state, level, pos)) {
            // broken a tick later, like a dripstone that lost its support, so a whole row goes one after another
            ticks.scheduleTick(pos, this, 2);
            return state;
        }
        boolean merged = state.getValue(THICKNESS) == SpeleothemThickness.TIP_MERGE;
        return state.setValue(THICKNESS, thickness(level, pos, tip, merged));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING)).get(state.getValue(THICKNESS));
    }

    @Override
    protected boolean isCollisionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
