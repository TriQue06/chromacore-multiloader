package net.trique.strangerdepths.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.trique.strangerdepths.entity.CelestineBlastEntity;
import net.trique.strangerdepths.entity.YasharEyeEntity;
import net.trique.strangerdepths.entity.YasharMesmerizeEntity;

/**
 * The light that some entities shed around them: Yashar Eyes, and for a moment a resonance blast. The game only lets
 * blocks give light, so this is added while the world is drawn: it moves along with the entity and leaves nothing behind,
 * but it does not keep monsters from spawning.
 */
public final class EntityLight {

    private static final int EYE_LIGHT = 5;
    /** Entities further away than this give no light, which saves redrawing the world around them. */
    private static final double RANGE = 64.0;

    /** The blocks the shining entities are in, and how brightly they shine. Replaced as a whole, never changed: chunks are built on other threads. */
    private static volatile Map<BlockPos, Integer> lights = Map.of();
    private static ClientLevel lightLevel;

    private EntityLight() {
    }

    /** After every client tick: finds the lights and redraws the surroundings of those that changed. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != lightLevel) {
            lightLevel = mc.level;
            lights = Map.of();
        }
        if (mc.level == null || mc.player == null) {
            return;
        }
        Map<BlockPos, Integer> now = new HashMap<>();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof YasharEyeEntity eye && eye.isAlive() && eye.closerThan(mc.player, RANGE)) {
                now.merge(BlockPos.containing(eye.getBoundingBox().getCenter()), EYE_LIGHT, Math::max);
            } else if (entity instanceof YasharMesmerizeEntity eye && eye.getHost() != null && eye.closerThan(mc.player, RANGE)) {
                LivingEntity host = eye.getHost();
                now.merge(BlockPos.containing(host.position().add(0.0, YasharMesmerizeEntity.lightHeight(host, eye.getSpellAge(0.0F)), 0.0)), EYE_LIGHT, Math::max);
            } else if (entity instanceof CelestineBlastEntity blast && blast.getLight() > 0 && blast.closerThan(mc.player, RANGE)) {
                now.merge(blast.blockPosition(), blast.getLight(), Math::max);
            }
        }
        Map<BlockPos, Integer> before = lights;
        if (now.equals(before)) {
            return;
        }
        lights = Map.copyOf(now);
        now.forEach((pos, light) -> {
            if (!light.equals(before.get(pos))) {
                redrawAround(mc, pos, Math.max(light, before.getOrDefault(pos, 0)));
            }
        });
        before.forEach((pos, light) -> {
            if (!now.containsKey(pos)) {
                redrawAround(mc, pos, light);
            }
        });
    }

    private static void redrawAround(Minecraft mc, BlockPos pos, int light) {
        mc.level.setSectionRangeDirty(
                SectionPos.blockToSectionCoord(pos.getX() - light),
                SectionPos.blockToSectionCoord(pos.getY() - light),
                SectionPos.blockToSectionCoord(pos.getZ() - light),
                SectionPos.blockToSectionCoord(pos.getX() + light),
                SectionPos.blockToSectionCoord(pos.getY() + light),
                SectionPos.blockToSectionCoord(pos.getZ() + light));
    }

    /** The block light these entities give at a position: one level less per block of distance. */
    public static int lightAt(BlockPos pos) {
        int light = 0;
        for (Map.Entry<BlockPos, Integer> source : lights.entrySet()) {
            light = Math.max(light, source.getValue() - Mth.floor(Math.sqrt(source.getKey().distSqr(pos))));
        }
        return light;
    }
}
