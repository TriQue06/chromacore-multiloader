package net.trique.chromacore.client;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.trique.chromacore.entity.YasharEyeEntity;
import net.trique.chromacore.entity.YasharMesmerizeEntity;

/**
 * The light Yashar Eyes shed around them. The game only lets blocks give light, so this is added while the world is
 * drawn: it moves along with the eye and leaves nothing behind, but it does not keep monsters from spawning.
 */
public final class YasharEyeLight {

    private static final int LIGHT_LEVEL = 5;
    /** Eyes further away than this give no light, which saves redrawing the world around them. */
    private static final double RANGE = 64.0;

    /** The blocks the shining eyes are in. Replaced as a whole, never changed: chunks are built on other threads. */
    private static volatile Set<BlockPos> lights = Set.of();
    private static ClientLevel lightLevel;

    private YasharEyeLight() {
    }

    /** After every client tick: finds the eyes and redraws the surroundings of those that changed place. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != lightLevel) {
            lightLevel = mc.level;
            lights = Set.of();
        }
        if (mc.level == null || mc.player == null) {
            return;
        }
        Set<BlockPos> now = new HashSet<>();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof YasharEyeEntity eye && eye.isAlive() && eye.closerThan(mc.player, RANGE)) {
                now.add(BlockPos.containing(eye.getBoundingBox().getCenter()));
            } else if (entity instanceof YasharMesmerizeEntity eye && eye.getHost() != null && eye.closerThan(mc.player, RANGE)) {
                LivingEntity host = eye.getHost();
                now.add(BlockPos.containing(host.position().add(0.0, YasharMesmerizeEntity.lightHeight(host, eye.getSpellAge(0.0F)), 0.0)));
            }
        }
        Set<BlockPos> before = lights;
        if (now.equals(before)) {
            return;
        }
        lights = Set.copyOf(now);
        now.stream().filter(pos -> !before.contains(pos)).forEach(pos -> redrawAround(mc, pos));
        before.stream().filter(pos -> !now.contains(pos)).forEach(pos -> redrawAround(mc, pos));
    }

    private static void redrawAround(Minecraft mc, BlockPos pos) {
        mc.level.setSectionRangeDirty(
                SectionPos.blockToSectionCoord(pos.getX() - LIGHT_LEVEL),
                SectionPos.blockToSectionCoord(pos.getY() - LIGHT_LEVEL),
                SectionPos.blockToSectionCoord(pos.getZ() - LIGHT_LEVEL),
                SectionPos.blockToSectionCoord(pos.getX() + LIGHT_LEVEL),
                SectionPos.blockToSectionCoord(pos.getY() + LIGHT_LEVEL),
                SectionPos.blockToSectionCoord(pos.getZ() + LIGHT_LEVEL));
    }

    /** The block light the eyes give at a position: one level less per block of distance. */
    public static int lightAt(BlockPos pos) {
        int light = 0;
        for (BlockPos eye : lights) {
            light = Math.max(light, LIGHT_LEVEL - Mth.floor(Math.sqrt(eye.distSqr(pos))));
        }
        return light;
    }
}
