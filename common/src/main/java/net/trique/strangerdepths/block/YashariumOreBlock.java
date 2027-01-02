package net.trique.strangerdepths.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.YashariumSpellEntity;

/**
 * Yasharium ore: drops a lot of experience, and when it is broken (mined or blown up, not pushed
 * by a piston) it sends out a brief Yasharium scan (see {@link YashariumSpellEntity}).
 */
public class YashariumOreBlock extends DropExperienceBlock {

    public YashariumOreBlock(IntProvider xpRange, Properties properties) {
        super(xpRange, properties);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (!movedByPiston) {
            YashariumSpellEntity.spawnOreScan(level, Vec3.atCenterOf(pos));
        }
    }
}
