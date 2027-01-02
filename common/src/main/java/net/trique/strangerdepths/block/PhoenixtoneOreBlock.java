package net.trique.strangerdepths.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.PhoenixOreBurstEntity;

/**
 * Phoenixtone ore: drops a lot of experience, and when it is broken (mined or blown up, not pushed
 * by a piston) it leaves a phoenix circle that bursts, setting everything around on fire and
 * knocking them back (see {@link PhoenixOreBurstEntity}).
 */
public class PhoenixtoneOreBlock extends DropExperienceBlock {

    public PhoenixtoneOreBlock(IntProvider xpRange, Properties properties) {
        super(xpRange, properties);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (!movedByPiston) {
            PhoenixOreBurstEntity.spawn(level, Vec3.atCenterOf(pos));
        }
    }
}
