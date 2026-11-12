package net.trique.chromacore.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jspecify.annotations.Nullable;

/**
 * A cluster that bursts when it stops existing, but only while it is attached (on any face: floor,
 * ceiling or wall) to its own charging block, e.g. a gravitium cluster on a Block of Gravitium.
 * The {@code on_crystal} flag follows the block it is attached to, whether the cluster was generated
 * or placed by a player; on any other block the cluster is inert.
 */
public abstract class BurstingClusterBlock extends AmethystClusterBlock {

    public static final BooleanProperty ON_CRYSTAL = BooleanProperty.create("on_crystal");

    protected BurstingClusterBlock(float height, float width, Properties properties) {
        super(height, width, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ON_CRYSTAL, false));
    }

    /** Whether {@code support} charges this cluster. */
    protected abstract boolean isCharger(BlockState support);

    /** The burst itself, run on the server when a charged cluster is removed. */
    protected abstract void burst(ServerLevel level, BlockPos pos, BlockState state);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ON_CRYSTAL);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        BlockPos support = context.getClickedPos().relative(state.getValue(FACING).getOpposite());
        return state.setValue(ON_CRYSTAL, this.isCharger(context.getLevel().getBlockState(support)));
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        BlockState updated = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        // only refresh while the cluster survives: when its support is broken it pops off still
        // carrying on_crystal=true, so it still bursts
        if (updated.is(this) && directionToNeighbour == state.getValue(FACING).getOpposite()) {
            updated = updated.setValue(ON_CRYSTAL, this.isCharger(neighbourState));
        }
        return updated;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (state.getValue(ON_CRYSTAL)) {
            this.burst(level, pos, state);
        }
    }
}
