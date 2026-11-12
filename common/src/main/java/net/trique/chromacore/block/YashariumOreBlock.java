package net.trique.chromacore.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.YashariumSpellEntity;

/**
 * Yasharium ore: drops a lot of experience, and when it is broken (mined or blown up, not pushed
 * by a piston) it leaves a horizontal yasharium sigil that blooms and bursts, healing everything
 * friendly around it (see {@link YashariumSpellEntity}).
 */
public class YashariumOreBlock extends DropExperienceBlock {

    public YashariumOreBlock(IntProvider xpRange, Properties properties) {
        super(xpRange, properties);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (!movedByPiston) {
            YashariumSpellEntity.spawnOreBurst(level, Vec3.atCenterOf(pos));
        }
    }
}
