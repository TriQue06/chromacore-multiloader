package net.trique.strangerdepths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.entity.GravitiumBurstEntity;
import net.trique.strangerdepths.entity.YashariumSpellEntity;
import net.trique.strangerdepths.registry.ModBlockTags;
import org.joml.Matrix4f;

/**
 * The visor and ore scans draw block frames and model outlines through walls:
 * <ul>
 *   <li>the Yashar Visor, to its wearer only: blocks in {@link ModBlockTags#YASHAR_VISOR_HIGHLIGHTED} and every mob
 *   within {@link #VISOR_RADIUS} blocks; frames shrink away over the last block before the edge (Spelunker's
 *   transition);</li>
 *   <li>a short wave from a broken Yasharium ore, showing ores and mobs in a 16-block cube.</li>
 * </ul>
 * Every frame grows into place when it first shows up (easing out with a little overshoot, mirroring the transition at
 * the edge). When a source has just started, the frames ripple outwards from its centre instead of all appearing at once.
 * <p>
 * Ghost Glowing uses server-selected targets with a Gravitium palette. Blocks are rescanned every
 * {@link #SCAN_INTERVAL} ticks (at once for a new source); mobs every tick.
 * Both loaders call the same two hooks, {@link #tick()} after every client tick and {@link #submit} while the level's
 * custom geometry is collected, so it looks exactly the same everywhere.
 */
public final class YasharSight {

    /**
     * Whether the player wears the Yashar Visor. The accessory slots come from Curios on NeoForge and
     * from Trinkets on Fabric, so each loader sets this.
     */
    public static Predicate<Player> visorWorn = player -> false;

    private static final int VISOR_RADIUS = 16;
    private static final int SCAN_INTERVAL = 10;
    /** Ticks a frame takes to grow into place. */
    private static final float APPEAR_TICKS = 8.0F;
    /** Ticks per block of the ripple as the visor turns on. */
    private static final float VISOR_RIPPLE = 0.6F;
    private static final float ORE_RIPPLE = (float) (YashariumSpellEntity.Kind.ORE.buildTicks
            / (YashariumSpellEntity.ORE_REACH * Math.sqrt(3.0)));
    /** The visor counts as newly started for this many ticks. */
    private static final int FRESH_TICKS = 20;

    /** The see-through text pipeline name tags use: no depth test, translucent. */
    private static final RenderType FRAME = RenderTypes.textSeeThrough(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/misc/yashar_sight.png"));
    /** Yasharium palette, the bright half. */
    private static final int[] COLORS = {0x22B53A, 0x4CD94A, 0x9BF06A, 0x4CD94A};
    private static final int[] GRAVITIUM_COLORS = {GravitiumBurstEntity.PALETTE[1], GravitiumBurstEntity.PALETTE[3],
            GravitiumBurstEntity.PALETTE[4], GravitiumBurstEntity.PALETTE[2]};

    /**
     * Where frames are shown: a sphere ({@code reach} = radius) or a cube ({@code reach} = half side) around
     * {@code center}, with its own block tag and overall size (the reveal shrinking away at its end).
     */
    private record Source(Object key, Vec3 center, boolean sphere, double reach, TagKey<Block> tag,
                          float strength, boolean fresh, float age) {

        boolean contains(Vec3 p, double margin) {
            double dx = p.x - this.center.x;
            double dy = p.y - this.center.y;
            double dz = p.z - this.center.z;
            if (this.sphere) {
                return dx * dx + dy * dy + dz * dz <= (this.reach + margin) * (this.reach + margin);
            }
            double r = this.reach + margin;
            return dx >= -r && dx < r && dy >= -r && dy < r && dz >= -r && dz < r;
        }
    }

    private static final String VISOR_KEY = "visor";

    private static List<Source> sources = List.of();
    private record GhostMark(YashariumSpellEntity pulse, YashariumSpellEntity.MobMark mark) {}

    private static final Map<Integer, List<GhostMark>> ghostMarks = new HashMap<>();
    private static final Map<Integer, List<Source>> mobSources = new HashMap<>();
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
    private static ClientLevel sightLevel;

    private YasharSight() {
    }

    // ---------------------------------------------------------------- tick: sources, scans, mobs

    /** After every client tick. */
    public static void tick() {
        clientTicks++;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        ClientLevel level = mc.level;
        if (level != sightLevel) {
            clear();
            sightLevel = level;
        }
        if (player == null || level == null) {
            clear();
            return;
        }

        List<Source> now = new ArrayList<>();
        ghostMarks.clear();
        mobSources.clear();
        if (visorWorn.test(player)) {
            visorTicks++;
            now.add(new Source(VISOR_KEY, player.getEyePosition(), true, VISOR_RADIUS,
                    ModBlockTags.YASHAR_VISOR_HIGHLIGHTED, 1.0F, visorTicks <= FRESH_TICKS, 0.0F));
        } else {
            visorTicks = 0;
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof YashariumSpellEntity spell) {
                var kind = spell.getKind();
                if (kind != YashariumSpellEntity.Kind.ORE) {
                    for (YashariumSpellEntity.MobMark mark : spell.mobMarks()) {
                        ghostMarks.computeIfAbsent(mark.entityId(), id -> new ArrayList<>()).add(new GhostMark(spell, mark));
                    }
                    continue;
                }
                float age = spell.getSpellAge(0.0F);
                float strength = spell.revealStrength(age);
                if (strength > 0.0F) {
                    now.add(new Source(spell.getId(), spell.position(), false, YashariumSpellEntity.ORE_REACH,
                            ModBlockTags.YASHARIUM_SCAN_ORES, strength, false, age));
                }
            }
        }
        if (now.isEmpty()) {
            clearYashar();
            return;
        }

        Set<Object> keys = new HashSet<>();
        boolean rescan = --scanTimer <= 0;
        for (Source source : now) {
            keys.add(source.key());
            if (rescan || !blocksBySource.containsKey(source.key())) {
                blocksBySource.put(source.key(), scan(level, source));
            }
            List<Mob> mobs = level.getEntitiesOfClass(Mob.class,
                    new AABB(source.center(), source.center()).inflate(source.reach() + 2.0),
                    mob -> mob.isAlive() && source.contains(mob.getBoundingBox().getCenter(), 0.0));
            mobsBySource.put(source.key(), mobs);
            for (Mob mob : mobs) {
                mobSources.computeIfAbsent(mob.getId(), id -> new ArrayList<>()).add(source);
            }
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
            if (!source.sphere()) {
                continue;
            }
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
        return source.fresh() ? (float) (at.distanceTo(source.center()) * VISOR_RIPPLE) : 0.0F;
    }

    private static void clear() {
        ghostMarks.clear();
        clearYashar();
    }

    private static void clearYashar() {
        sources = List.of();
        mobSources.clear();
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
        int minX = Mth.floor(c.x) - r, maxX = Mth.floor(c.x) + r;
        int minY = Mth.floor(c.y) - r, maxY = Mth.floor(c.y) + r;
        int minZ = Mth.floor(c.z) - r, maxZ = Mth.floor(c.z) + r;
        int minSx = SectionPos.blockToSectionCoord(minX), maxSx = SectionPos.blockToSectionCoord(maxX);
        int minSy = SectionPos.blockToSectionCoord(minY), maxSy = SectionPos.blockToSectionCoord(maxY);
        int minSz = SectionPos.blockToSectionCoord(minZ), maxSz = SectionPos.blockToSectionCoord(maxZ);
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
                    for (int y = Math.max(0, minY - baseY); y <= Math.min(15, maxY - baseY); y++) {
                        for (int z = Math.max(0, minZ - baseZ); z <= Math.min(15, maxZ - baseZ); z++) {
                            for (int x = Math.max(0, minX - baseX); x <= Math.min(15, maxX - baseX); x++) {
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
        ClientLevel level = mc.level;
        if (active.isEmpty() || mc.player == null || level == null || level != sightLevel) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float time = clientTicks + partial;
        Vec3 camera = levelState.cameraRenderState.pos;
        Vec3 eye = mc.player.getEyePosition(partial);

        // The biggest frame any source gives each block.
        Map<BlockPos, Float> blocks = new HashMap<>();
        for (Source source : active) {
            for (BlockPos pos : blocksBySource.getOrDefault(source.key(), List.of())) {
                Vec3 at = Vec3.atCenterOf(pos);
                float size = sourceSize(source, eye, at) * frameAppearance(source, at, blockSince.get(pos), time, partial);
                blocks.merge(pos, size, Math::max);
            }
        }

        collector.submitCustomGeometry(poseStack, FRAME, (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            blocks.forEach((pos, size) -> {
                float h = 0.502F * size;
                if (h > 0.01F) {
                    box(buffer, matrix, (float) (pos.getX() + 0.5 - camera.x), (float) (pos.getY() + 0.5 - camera.y),
                            (float) (pos.getZ() + 0.5 - camera.z), h, h, h, shimmer(pos.hashCode(), time, COLORS));
                }
            });
        });
    }

    /** A render-only outline color, or zero when neither scan has revealed this model. */
    public static int outlineColor(Entity entity, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || entity.isSpectator()
                || mc.player == null || mc.level != sightLevel) {
            return 0;
        }
        int id = entity.getId();
        float time = clientTicks + partial;
        float ghost = 0.0F;
        for (GhostMark mark : ghostMarks.getOrDefault(id, List.of())) {
            ghost = Math.max(ghost, mark.pulse().markStrength(mark.pulse().getSpellAge(partial), mark.mark()));
        }
        if (ghost > 0.02F) {
            return outlineTint(id, time, ghost, GRAVITIUM_COLORS);
        }
        Vec3 center = entity.getBoundingBox().getCenter();
        Vec3 eye = mc.player.getEyePosition(partial);
        float yashar = 0.0F;
        for (Source source : mobSources.getOrDefault(id, List.of())) {
            float strength = sourceSize(source, eye, center) * frameAppearance(source, center, mobSince.get(id), time, partial);
            yashar = Math.max(yashar, strength);
        }
        return yashar > 0.02F ? outlineTint(id, time, yashar, COLORS) : 0;
    }

    private static int outlineTint(int id, float time, float strength, int[] palette) {
        int color = shimmer(id * 31, time, palette);
        return ARGB.opaque(ARGB.srgbLerp(Mth.clamp(strength, 0.0F, 1.0F), 0xFF161622, color));
    }

    private static float frameAppearance(Source source, Vec3 at, Float since, float time, float partial) {
        if (source.sphere()) {
            return appear(since, time);
        }
        float delay = (float) at.distanceTo(source.center()) * ORE_RIPPLE;
        return Mth.clamp((source.age() + partial - delay) / 4.0F, 0.0F, 1.0F);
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

    /** The colour of the glow around a Yashar Eye, the same drifting green as the frames. */
    public static int glowColor(int entityId, float time) {
        return shimmer(entityId * 31, time, COLORS);
    }

    /** A yasharium green that drifts through the palette, each frame at its own phase. */
    private static int shimmer(int seed, float time, int[] palette) {
        float phase = (Mth.murmurHash3Mixer(seed) & 1023) / 1024.0F;
        float t = (time / 40.0F + phase) % 1.0F * palette.length;
        int i = (int) t;
        return ARGB.opaque(ARGB.srgbLerp(t - i, palette[i % palette.length], palette[(i + 1) % palette.length]));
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
