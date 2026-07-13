package net.trique.chromacore.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

public class ChromacoreSpawnRules {

    public static boolean checkAllaySpawnRules(EntityType<Allay> type, LevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random) {
        return pos.getY() < level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos).getY()
                && level.getMaxLocalRawBrightness(pos) < 7
                && Mob.checkMobSpawnRules(type, level, spawnReason, pos, random);
    }
}
