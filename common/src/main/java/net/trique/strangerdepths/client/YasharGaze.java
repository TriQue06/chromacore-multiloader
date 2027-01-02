package net.trique.strangerdepths.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.entity.YasharEyeEntity;
import net.trique.strangerdepths.entity.YasharMesmerizeEntity;
import org.jspecify.annotations.Nullable;

/**
 * What a Yashar Eye, or someone who turned into one with Yashar Mesmerize, does to the player who looks at it or just past it: the view dives into yasharium and yasharite
 * colours, the camera turns heavily, and the eye keeps dragging it back, so whoever stops fighting for a moment stares
 * at it again. Turning far enough away, breaking the line of sight or killing the eye ends it, and the Yashar Visor
 * prevents it. All of it happens on this player's screen; the server knows nothing about it.
 */
public final class YasharGaze {

    /** How far away an eye still captivates, in blocks. */
    private static final double RANGE = 32.0;
    /** An eye captivates whoever looks this close to it, in degrees... */
    private static final double CATCH_ANGLE = 15.0;
    /** ...and lets go only once they look this far away from it. */
    private static final double RELEASE_ANGLE = 45.0;
    private static final float FADE_IN_TICKS = 10.0F;
    private static final float FADE_OUT_TICKS = 10.0F;
    /** How much of the camera's turning speed is lost. */
    private static final double TURN_LOSS = 0.65;
    /** The eye pulls the camera back by this many times the remaining angle per second... */
    private static final double PULL = 6.0;
    /** ...but never faster than this many degrees per second. */
    private static final double MAX_PULL = 160.0;
    /** {@link LocalPlayer#turn} takes mouse movement, of which one unit turns the camera this many degrees. */
    private static final double DEGREES_PER_TURN = 0.15;

    private static final Identifier IRIS = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/misc/yashar_gaze.png");
    private static final int WASH = 0x147F59;
    private static final int EDGE = 0x103336;
    /** Ticks one ring of the iris takes to rush past the viewer. */
    private static final float DIVE_TICKS = 70.0F;

    /** The eye that holds the player's gaze right now. */
    @Nullable
    private static LivingEntity eye;
    /** Everyone in sight who bears Yashar Mesmerize. */
    private static Set<LivingEntity> bearers = Set.of();
    private static float strength;
    private static float lastStrength;

    private YasharGaze() {
    }

    /** After every client tick. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        lastStrength = strength;
        if (mc.player == null || mc.level == null) {
            eye = null;
            bearers = Set.of();
            strength = 0.0F;
            lastStrength = 0.0F;
            return;
        }
        bearers = findBearers(mc.level);
        if (eye == null || !canCaptivate(mc.player, eye, RELEASE_ANGLE)) {
            eye = findEye(mc.player);
        }
        strength = eye != null
                ? Math.min(1.0F, strength + 1.0F / FADE_IN_TICKS)
                : Math.max(0.0F, strength - 1.0F / FADE_OUT_TICKS);
    }

    /** The eye closest to where the player looks, if one is close enough to captivate. */
    @Nullable
    private static LivingEntity findEye(LocalPlayer player) {
        AABB area = player.getBoundingBox().inflate(RANGE);
        List<LivingEntity> eyes = new ArrayList<>(player.level().getEntitiesOfClass(YasharEyeEntity.class, area));
        eyes.addAll(bearers);
        eyes.remove(player);
        return eyes.stream()
                .filter(candidate -> canCaptivate(player, candidate, CATCH_ANGLE))
                .min(Comparator.comparingDouble(candidate -> angleTo(player, candidate, 1.0F)))
                .orElse(null);
    }

    private static Set<LivingEntity> findBearers(ClientLevel level) {
        Set<LivingEntity> found = new HashSet<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof YasharMesmerizeEntity spell && spell.isMesmerizing() && spell.getHost() != null) {
                found.add(spell.getHost());
            }
        }
        return found;
    }

    /** Whether an entity captivates like a Yashar Eye right now, and so glows like one. */
    public static boolean isBearer(LivingEntity entity) {
        return bearers.contains(entity);
    }

    private static boolean canCaptivate(LocalPlayer player, LivingEntity eye, double maxAngle) {
        return eye.isAlive() && !eye.isRemoved() && player.isAlive() && !player.isSpectator()
                && player.closerThan(eye, RANGE)
                && angleTo(player, eye, 1.0F) <= maxAngle
                && !YasharSight.visorWorn.test(player)
                && player.hasLineOfSight(eye)
                && (eye instanceof YasharEyeEntity || isBearer(eye));
    }

    /** Degrees between where the player looks and the middle of the eye. */
    private static double angleTo(LocalPlayer player, LivingEntity eye, float partial) {
        Vec3 toEye = eye.getEyePosition(partial).subtract(player.getEyePosition(partial)).normalize();
        return Math.toDegrees(Math.acos(Mth.clamp(toEye.dot(player.getViewVector(partial)), -1.0, 1.0)));
    }

    /** Every frame, before the mouse turns the camera: drags the view back towards the eye. */
    public static void pull(double seconds) {
        Minecraft mc = Minecraft.getInstance();
        if (eye == null || mc.player == null) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double angle = angleTo(mc.player, eye, partial);
        if (angle < 0.01) {
            return;
        }
        seconds = Math.min(seconds, 0.1);
        double step = Math.min(angle * (1.0 - Math.exp(-PULL * seconds)), MAX_PULL * seconds) * strength(partial);
        Vec3 toEye = eye.getEyePosition(partial).subtract(mc.player.getEyePosition(partial));
        double yaw = Math.toDegrees(Math.atan2(-toEye.x, toEye.z));
        double pitch = Math.toDegrees(-Math.atan2(toEye.y, toEye.horizontalDistance()));
        double part = step / angle / DEGREES_PER_TURN;
        mc.player.turn(Mth.wrapDegrees(yaw - mc.player.getYRot()) * part, (pitch - mc.player.getXRot()) * part);
    }

    /** From 0 (free) to 1 (fully captivated), easing in and out. */
    private static float strength(float partial) {
        return Mth.smoothstep(Mth.lerp(partial, lastStrength, strength));
    }

    /** What the camera's turning speed is multiplied by. */
    public static double turnSpeed() {
        return 1.0 - TURN_LOSS * strength(1.0F);
    }

    /** What the field of view is multiplied by: a quick plunge towards the eye that settles into a slight zoom. */
    public static float fieldOfView() {
        float s = strength(1.0F);
        return 1.0F - 0.15F * s - 0.15F * Mth.sin(s * Mth.PI);
    }

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float s = strength(partial);
        if (s <= 0.0F) {
            return;
        }
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        graphics.fill(0, 0, width, height, ARGB.color(Math.round(s * 0.3F * 255), WASH));

        // the iris closes in around the view, while two more keep rushing past it
        iris(graphics, width, height, 1.1F + 1.4F * (1.0F - s), s * 0.6F);
        float time = (mc.level.getGameTime() % 24000L + partial) / DIVE_TICKS;
        for (int ring = 0; ring < 2; ring++) {
            float progress = (time + ring * 0.5F) % 1.0F;
            iris(graphics, width, height, 1.0F + 1.5F * progress * progress, s * 0.35F * Mth.sin(progress * Mth.PI));
        }
        Vignette.render(graphics, width, height, EDGE, s * 0.6F, 16, 36);
    }

    /** The iris picture in the middle of the screen; at a scale of 1 it just covers the longer side. */
    private static void iris(GuiGraphicsExtractor graphics, int width, int height, float scale, float alpha) {
        int size = Mth.ceil(Math.max(width, height) * scale);
        graphics.blit(RenderPipelines.GUI_TEXTURED, IRIS, (width - size) / 2, (height - size) / 2, 0.0F, 0.0F,
                size, size, size, size, ARGB.white(alpha));
    }
}
