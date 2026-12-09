package net.trique.chromacore.client.sight;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.Constants;
import net.trique.chromacore.entity.YashariumSpellEntity;
import net.trique.chromacore.registry.ModBlockTags;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * X-ray sight in yasharium green, Mythic Upgrades' Spelunker effect without the effect: blocks and mobs drawn as glowing
 * green frames that show through walls. Two things give it:
 * <ul>
 *   <li>the Yashar Visor, to its wearer only: blocks in {@link ModBlockTags#YASHAR_VISOR_HIGHLIGHTED} and every mob
 *   within {@link #VISOR_RADIUS} blocks; frames shrink away over the last block before the edge (Spelunker's
 *   transition);</li>
 *   <li>a Yasharium Wand reveal ({@link YashariumSpellEntity}, kind WAND), to every player who can see the spell: the
 *   same blocks as the visor and every mob in its 32x32x32 cube, until it shrinks away at its end.</li>
 * </ul>
 * Every frame grows into place when it first shows up (easing out with a little overshoot, mirroring the transition at
 * the edge). When a source has just started, the frames ripple outwards from its centre instead of all appearing at once.
 * <p>
 * Everything is client side: the client already has the blocks and mobs around the player, so nothing is sent over the
 * network. Blocks are rescanned every {@link #SCAN_INTERVAL} ticks (at once for a new source); mobs every tick.
 * Both loaders call the same two hooks, {@link #tick()} after every client tick and {@link #submit} while the level's
 * custom geometry is collected, so it looks exactly the same everywhere.
 */
public final class YasharSight {

    /**
     * Whether the player wears the Yashar Visor. The visor is a Curios accessory, so the loader that has Curios
     * (NeoForge) sets this; elsewhere nobody can wear it.
     */
    public static Predicate<Player> visorWorn = player -> false;

    private static final int VISOR_RADIUS = 16;
    private static final int SCAN_INTERVAL = 10;
    /** Ticks a frame takes to grow into place. */
    private static final float APPEAR_TICKS = 8.0F;
    /** Ticks per block of the ripple a newly started source sends out (the wand's keeps pace with its ground wave). */
    private static final float VISOR_RIPPLE = 0.6F;
    private static final float WAND_RIPPLE = 1.0F;
    /** A source counts as newly started for this many ticks. */
    private static final int FRESH_TICKS = 20;

    /** The see-through text pipeline name tags use: no depth test, translucent. */
    private static final RenderType FRAME = RenderTypes.textSeeThrough(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/misc/yashar_sight.png"));
    /** Yasharium palette, the bright half. */
    private static final int[] COLORS = {0x22B53A, 0x4CD94A, 0x9BF06A, 0x4CD94A};

    /**
     * Where frames are shown: a sphere ({@code reach} = radius) or a cube ({@code reach} = half side) around
     * {@code center}, with its own block tag and overall size (the reveal shrinking away at its end).
     */
    private record Source(Object key, Vec3 center, boolean sphere, double reach, TagKey<Block> tag,
                          float strength, boolean fresh, float rippleTicksPerBlock) {

        boolean contains(Vec3 p, double margin) {
            double dx = p.x - this.center.x;
            double dy = p.y - this.center.y;
            double dz = p.z - this.center.z;
            if (this.sphere) {
                return dx * dx + dy * dy + dz * dz <= (this.reach + margin) * (this.reach + margin);
            }
            double r = this.reach + margin;
            return Math.abs(dx) <= r && Math.abs(dy) <= r && Math.abs(dz) <= r;
        }
    }

    private static final String VISOR_KEY = "visor";

    private static List<Source> sources = List.of();
    /** Per source key: the blocks it found at its last scan. */
    private static final Map<Object, List<BlockPos>> blocksBySource = new HashMap<>();
    /** Per source key: the mobs inside it this tick. */
    private static final Map<Object, List<Mob>> mobsBySource = new HashMap<>();
    /** When each shown block and mob (by entity id) starts growing in, in {@link #clientTicks}. */
    private static final Map<BlockPos, Float> blockSince = new HashMap<>();
    private static final Map<Integer, Float> mobSince = new HashMap<>();

    private static long clientTicks;
    private static int scanTimer;
    private static int visorTicks;

    private YasharSight() {
    }

    // ---------------------------------------------------------------- tick: sources, scans, mobs

    /** After every client tick. */
    public static void tick() {
        clientTicks++;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            clear();
            return;
        }

        List<Source> now = new ArrayList<>();
        if (visorWorn.test(player)) {
            visorTicks++;
            now.add(new Source(VISOR_KEY, player.getEyePosition(), true, VISOR_RADIUS,
                    ModBlockTags.YASHAR_VISOR_HIGHLIGHTED, 1.0F, visorTicks <= FRESH_TICKS, VISOR_RIPPLE));
        } else {
            visorTicks = 0;
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof YashariumSpellEntity spell && spell.getKind() == YashariumSpellEntity.Kind.WAND) {
                float age = spell.getSpellAge(0.0F);
                float strength = spell.revealStrength(age);
                if (strength > 0.0F) {
                    now.add(new Source(spell.getId(), spell.revealCenter(), false, YashariumSpellEntity.REVEAL_REACH,
                            ModBlockTags.YASHAR_VISOR_HIGHLIGHTED, strength, age <= FRESH_TICKS, WAND_RIPPLE));
                }
            }
        }
        if (now.isEmpty()) {
            clear();
            return;
        }

        Set<Object> keys = new HashSet<>();
        boolean rescan = --scanTimer <= 0;
        for (Source source : now) {
            keys.add(source.key());
            if (rescan || !blocksBySource.containsKey(source.key())) {
                blocksBySource.put(source.key(), scan(level, source));
            }
            mobsBySource.put(source.key(), level.getEntitiesOfClass(Mob.class,
                    new AABB(source.center(), source.center()).inflate(source.reach() + 2.0),
                    mob -> mob.isAlive() && source.contains(mob.getBoundingBox().getCenter(), 0.0)));
        }
        if (rescan) {
            scanTimer = SCAN_INTERVAL;
        }
        blocksBySource.keySet().retainAll(keys);
        mobsBySource.keySet().retainAll(keys);
        sources = now;

        // when each new frame starts growing in; forget the ones no source shows any more
        float time = clientTicks;
        Set<BlockPos> shownBlocks = new HashSet<>();
        Set<Integer> shownMobs = new HashSet<>();
        for (Source source : now) {
            for (BlockPos pos : blocksBySource.get(source.key())) {
                shownBlocks.add(pos);
                blockSince.computeIfAbsent(pos, p -> time + rippleDelay(source, Vec3.atCenterOf(p)));
            }
            for (Mob mob : mobsBySource.get(source.key())) {
                shownMobs.add(mob.getId());
                mobSince.computeIfAbsent(mob.getId(), id -> time + rippleDelay(source, mob.getBoundingBox().getCenter()));
            }
        }
        blockSince.keySet().retainAll(shownBlocks);
        mobSince.keySet().retainAll(shownMobs);
    }

    private static float rippleDelay(Source source, Vec3 at) {
        return source.fresh() ? (float) (at.distanceTo(source.center()) * source.rippleTicksPerBlock()) : 0.0F;
    }

    private static void clear() {
        sources = List.of();
        blocksBySource.clear();
        mobsBySource.clear();
        blockSince.clear();
        mobSince.clear();
        scanTimer = 0;
        visorTicks = 0;
    }

    /** Every block of the source's tag inside it, section by section (sections without one are skipped). */
    private static List<BlockPos> scan(ClientLevel level, Source source) {
        List<BlockPos> found = new ArrayList<>();
        Vec3 c = source.center();
        int r = Mth.ceil(source.reach());
        TagKey<Block> tag = source.tag();
        int minSx = SectionPos.blockToSectionCoord(Mth.floor(c.x) - r);
        int maxSx = SectionPos.blockToSectionCoord(Mth.floor(c.x) + r);
        int minSy = SectionPos.blockToSectionCoord(Mth.floor(c.y) - r);
        int maxSy = SectionPos.blockToSectionCoord(Mth.floor(c.y) + r);
        int minSz = SectionPos.blockToSectionCoord(Mth.floor(c.z) - r);
        int maxSz = SectionPos.blockToSectionCoord(Mth.floor(c.z) + r);
        for (int sx = minSx; sx <= maxSx; sx++) {
            for (int sz = minSz; sz <= maxSz; sz++) {
                LevelChunk chunk = level.getChunkSource().getChunk(sx, sz, false);
                if (chunk == null) {
                    continue;
                }
                for (int sy = minSy; sy <= maxSy; sy++) {
                    int index = level.getSectionIndexFromSectionY(sy);
                    if (index < 0 || index >= level.getSectionsCount()) {
                        continue;
                    }
                    LevelChunkSection section = chunk.getSection(index);
                    if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(tag))) {
                        continue;
                    }
                    int baseX = SectionPos.sectionToBlockCoord(sx);
                    int baseY = SectionPos.sectionToBlockCoord(sy);
                    int baseZ = SectionPos.sectionToBlockCoord(sz);
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                if (section.getBlockState(x, y, z).is(tag)
                                        && source.contains(new Vec3(baseX + x + 0.5, baseY + y + 0.5, baseZ + z + 0.5), 0.0)) {
                                    found.add(new BlockPos(baseX + x, baseY + y, baseZ + z));
                                }
                            }
                        }
                    }
                }
            }
        }
        return found;
    }

    // ---------------------------------------------------------------- drawing

    /** While the level's custom geometry is collected (camera-relative pose stack). */
    public static void submit(LevelRenderState levelState, SubmitNodeCollector collector, PoseStack poseStack) {
        List<Source> active = sources;
        Minecraft mc = Minecraft.getInstance();
        if (active.isEmpty() || mc.player == null || mc.level == null) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float time = clientTicks + partial;
        Vec3 camera = levelState.cameraRenderState.pos;
        Vec3 eye = mc.player.getEyePosition(partial);

        // the biggest size any source gives each block and mob
        Map<BlockPos, Float> blocks = new HashMap<>();
        Map<Mob, Float> mobs = new HashMap<>();
        for (Source source : active) {
            for (BlockPos pos : blocksBySource.getOrDefault(source.key(), List.of())) {
                float size = sourceSize(source, eye, Vec3.atCenterOf(pos)) * appear(blockSince.get(pos), time);
                blocks.merge(pos, size, Math::max);
            }
            for (Mob mob : mobsBySource.getOrDefault(source.key(), List.of())) {
                Vec3 at = mob.getBoundingBox().getCenter();
                float size = sourceSize(source, eye, at) * appear(mobSince.get(mob.getId()), time);
                mobs.merge(mob, size, Math::max);
            }
        }

        collector.submitCustomGeometry(poseStack, FRAME, (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            blocks.forEach((pos, size) -> {
                float h = 0.502F * size;
                if (h > 0.01F) {
                    box(buffer, matrix, (float) (pos.getX() + 0.5 - camera.x), (float) (pos.getY() + 0.5 - camera.y),
                            (float) (pos.getZ() + 0.5 - camera.z), h, h, h, shimmer(pos.hashCode(), time));
                }
            });
            mobs.forEach((mob, size) -> {
                if (size <= 0.01F) {
                    return;
                }
                // where the mob is drawn this frame, between its last two positions
                Vec3 offset = mob.getPosition(partial).subtract(mob.position());
                AABB bb = mob.getBoundingBox().move(offset).inflate(0.05);
                Vec3 c = bb.getCenter();
                box(buffer, matrix, (float) (c.x - camera.x), (float) (c.y - camera.y), (float) (c.z - camera.z),
                        (float) bb.getXsize() * 0.5F * size, (float) bb.getYsize() * 0.5F * size, (float) bb.getZsize() * 0.5F * size,
                        shimmer(mob.getId() * 31, time));
            });
        });
    }

    /** Size a source gives a frame at {@code at}: the visor's Spelunker transition at its edge, the reveal's strength. */
    private static float sourceSize(Source source, Vec3 eye, Vec3 at) {
        if (!source.sphere()) {
            return source.strength();
        }
        double max = source.reach() * source.reach();
        double min = (source.reach() - 1.0) * (source.reach() - 1.0);
        double distSqr = eye.distanceToSqr(at);
        if (distSqr > max) {
            return 0.0F;
        }
        return distSqr <= min ? 1.0F : easeOutCirc((float) (1.0 - (distSqr - min) / (max - min)));
    }

    /** 0 before the frame's start, then growing to full size over {@link #APPEAR_TICKS} with a little overshoot. */
    private static float appear(Float since, float time) {
        if (since == null) {
            return 1.0F;
        }
        float x = (time - since) / APPEAR_TICKS;
        if (x <= 0.0F) {
            return 0.0F;
        }
        return x >= 1.0F ? 1.0F : easeOutBack(x);
    }

    /** A yasharium green that drifts through the palette, each frame at its own phase. */
    private static int shimmer(int seed, float time) {
        float phase = (Mth.murmurHash3Mixer(seed) & 1023) / 1024.0F;
        float t = (time / 40.0F + phase) % 1.0F * COLORS.length;
        int i = (int) t;
        return ARGB.opaque(ARGB.srgbLerp(t - i, COLORS[i % COLORS.length], COLORS[(i + 1) % COLORS.length]));
    }

    private static float easeOutCirc(float x) {
        return (float) Math.sqrt(Math.max(0.0, 1.0 - Math.pow(x - 1.0, 2.0)));
    }

    private static float easeOutBack(float x) {
        float c1 = 1.7F;
        float u = x - 1.0F;
        return 1.0F + (c1 + 1.0F) * u * u * u + c1 * u * u;
    }

    /** A box with half sizes (hx, hy, hz) around (x, y, z), every face framed by the texture, wound outwards. */
    private static void box(VertexConsumer buffer, Matrix4f m, float x, float y, float z, float hx, float hy, float hz, int color) {
        float x0 = x - hx, x1 = x + hx, y0 = y - hy, y1 = y + hy, z0 = z - hz, z1 = z + hz;
        // down, up
        quad(buffer, m, color, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(buffer, m, color, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        // north, south
        quad(buffer, m, color, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        quad(buffer, m, color, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        // west, east
        quad(buffer, m, color, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(buffer, m, color, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
    }

    private static void quad(VertexConsumer buffer, Matrix4f m, int color,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        int light = LightCoordsUtil.FULL_BRIGHT;
        buffer.addVertex(m, ax, ay, az).setColor(color).setUv(0.0F, 1.0F).setLight(light);
        buffer.addVertex(m, bx, by, bz).setColor(color).setUv(1.0F, 1.0F).setLight(light);
        buffer.addVertex(m, cx, cy, cz).setColor(color).setUv(1.0F, 0.0F).setLight(light);
        buffer.addVertex(m, dx, dy, dz).setColor(color).setUv(0.0F, 0.0F).setLight(light);
    }
}
