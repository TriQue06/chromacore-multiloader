package net.trique.strangerdepths.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.GravitiumBurstEntity;
import net.trique.strangerdepths.entity.YashariumSpellEntity;
import net.trique.strangerdepths.registry.ModBlocks;
import net.trique.strangerdepths.registry.ModSounds;
import org.jspecify.annotations.Nullable;

/**
 * Gravitium Cluster. It is charged while attached, on any face, to a Block of Gravitium; the {@code on_crystal} flag
 * follows the block it is attached to, whether it was generated or placed by a player. On any other block it is inert.
 *
 * When a charged cluster stops existing it bursts with the shadowstep dagger's magic: a dark
 * gravitium sprite blooms out over half a second, and every living thing caught
 * in the 8x8x8 cube around it is blinked to a random spot in that area three times in a row, each
 * blink leaving a puff of shadow behind.
 */
public class GravitiumClusterBlock extends AmethystClusterBlock {

    public static final BooleanProperty ON_CRYSTAL = BooleanProperty.create("on_crystal");

    /** Half the side of the 8x8x8 cube the burst reaches and the blinks land in. */
    public static final double BURST_REACH = 4.0;
    /** Number of blinks; the first happens at once, the others are spaced by {@link #BLINK_INTERVAL}. */
    public static final int BLINKS = 3;
    public static final int BLINK_INTERVAL = 6;
    private static final int BLINK_ATTEMPTS = 24;

    private static final int SHADOW_PURPLE = 0x432862;
    private static final int SHADOW_LIGHT = 0x79549C;

    public GravitiumClusterBlock(float height, float width, Properties properties) {
        super(height, width, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ON_CRYSTAL, false));
    }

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
        return state.setValue(ON_CRYSTAL, isCharger(context.getLevel().getBlockState(support)));
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        BlockState updated = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        // only refresh while the cluster survives: when its support is broken it pops off still
        // carrying on_crystal=true, so it still bursts
        if (updated.is(this) && directionToNeighbour == state.getValue(FACING).getOpposite()) {
            updated = updated.setValue(ON_CRYSTAL, isCharger(neighbourState));
        }
        return updated;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (state.getValue(ON_CRYSTAL)) {
            burst(level, pos, state);
        }
    }

    /** Whether {@code support} charges this cluster. */
    private static boolean isCharger(BlockState support) {
        return support.is(ModBlocks.GRAVITIUM_BLOCK.get());
    }

    private static void burst(ServerLevel level, BlockPos pos, BlockState state) {
        Vec3 center = Vec3.atCenterOf(pos);
        AABB area = new AABB(center, center).inflate(BURST_REACH);
        List<LivingEntity> caught = level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive);
        YashariumSpellEntity.spawnGhostWave(level, center, LivingEntity.class);
        GravitiumBurstEntity burst = GravitiumBurstEntity.spawn(level, center, state.getValue(FACING));
        burst.setBlinkTargets(caught);
        level.playSound(null, center.x, center.y, center.z, ModSounds.GRAVITIUM_BURST.get(), SoundSource.BLOCKS,
                1.0F, 0.92F + level.getRandom().nextFloat() * 0.16F);
        for (LivingEntity entity : caught) {
            blink(level, entity, center);
        }
    }

    /** Teleports {@code entity} to a random free spot within the burst area around {@code center}. */
    public static void blink(ServerLevel level, LivingEntity entity, Vec3 center) {
        if (!entity.isAlive() || entity.level() != level) {
            return;
        }
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < BLINK_ATTEMPTS; attempt++) {
            double x = Mth.floor(center.x + (random.nextDouble() * 2.0 - 1.0) * BURST_REACH) + 0.5;
            double z = Mth.floor(center.z + (random.nextDouble() * 2.0 - 1.0) * BURST_REACH) + 0.5;
            int top = Mth.floor(center.y + BURST_REACH);
            int bottom = Mth.floor(center.y - BURST_REACH);
            // drop from a random height in the area onto the first solid footing below it
            int startY = bottom + random.nextInt(top - bottom + 1);
            for (int y = startY; y >= bottom - 2; y--) {
                BlockPos feet = BlockPos.containing(x, y, z);
                BlockPos below = feet.below();
                if (level.getBlockState(below).getCollisionShape(level, below).isEmpty()) {
                    continue;
                }
                Vec3 to = new Vec3(x, y, z);
                AABB box = entity.getBoundingBox().move(to.subtract(entity.position()));
                if (!level.noCollision(entity, box) || level.containsAnyLiquid(box)) {
                    break;
                }
                Vec3 from = entity.position();
                if (entity.isPassenger()) {
                    entity.stopRiding();
                }
                entity.teleportTo(to.x, to.y, to.z);
                entity.resetFallDistance();
                shadowPuff(level, from, entity.getBbHeight());
                shadowPuff(level, to, entity.getBbHeight());
                level.playSound(null, from.x, from.y, from.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS,
                        0.6F, 0.55F + random.nextFloat() * 0.2F);
                level.playSound(null, to.x, to.y, to.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS,
                        0.8F, 0.6F + random.nextFloat() * 0.2F);
                return;
            }
        }
    }

    private static void shadowPuff(ServerLevel level, Vec3 pos, float height) {
        double y = pos.y + height * 0.5;
        level.sendParticles(new DustParticleOptions(SHADOW_PURPLE, 1.5F), pos.x, y, pos.z, 14, 0.35, height * 0.3, 0.35, 0.02);
        level.sendParticles(new DustParticleOptions(SHADOW_LIGHT, 1.3F), pos.x, y, pos.z, 10, 0.35, height * 0.3, 0.35, 0.02);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, y, pos.z, 8, 0.3, height * 0.25, 0.3, 0.01);
        level.sendParticles(ParticleTypes.PORTAL, pos.x, y, pos.z, 16, 0.3, height * 0.3, 0.3, 0.4);
    }
}
