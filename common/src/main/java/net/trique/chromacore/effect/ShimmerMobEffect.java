package net.trique.chromacore.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.Constants;
import net.trique.chromacore.entity.ShimmerBurstEntity;
import net.trique.chromacore.registry.ModSounds;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shimmer ("Işıltı"): the synergy of shimmerbloom dust and the purple cave mushroom.
 * Enormous regeneration and strength, at the price of sanity:
 * <ul>
 *   <li>onset: dark burst of 2D shimmer glyphs, scream, music; the body swells over 1.5 s</li>
 *   <li>involuntary lurches: every few seconds the body is thrown a few steps in a random direction</li>
 *   <li>shimmer blasts: explosions burst around the drinker (they never hurt the drinker or blocks)</li>
 *   <li>screams, and now and then a blackout: blind, slowed, nauseous for a moment</li>
 *   <li>end: an exhale and a calm, fading glyph drift</li>
 * </ul>
 * The scale modifier doubles as the client-visible "this entity is shimmering" flag: attribute
 * modifiers are synced to every tracking client, so the aura and glitch rendering work for any entity.
 */
public class ShimmerMobEffect extends MobEffect {

    public static final Identifier SCALE_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "effect.shimmer.scale");
    public static final double MAX_SCALE_BONUS = 0.33;
    private static final double GROW_PER_TICK = MAX_SCALE_BONUS / 30.0;

    private static final WeightedList<ExplosionParticleInfo> BLAST_PARTICLES = WeightedList.<ExplosionParticleInfo>builder()
            .add(new ExplosionParticleInfo(ParticleTypes.REVERSE_PORTAL, 0.6F, 1.0F))
            .add(new ExplosionParticleInfo(ParticleTypes.WITCH, 0.8F, 1.0F))
            .build();

    private static final Map<LivingEntity, State> STATES = Collections.synchronizedMap(new WeakHashMap<>());

    private static final class State {
        long nextLurch;
        long nextBlast;
        long nextScream;
        long nextBlackout;
        boolean ended;

        static State fresh(long now, RandomSource random) {
            State s = new State();
            s.nextLurch = now + 60 + random.nextInt(60);
            s.nextBlast = now + 90 + random.nextInt(60);
            s.nextScream = now + 160 + random.nextInt(120);
            s.nextBlackout = now + 500 + random.nextInt(300);
            return s;
        }
    }

    public ShimmerMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    public static boolean isShimmering(LivingEntity entity) {
        AttributeInstance scale = entity.getAttribute(Attributes.SCALE);
        return scale != null && scale.hasModifier(SCALE_ID);
    }

    private Holder<MobEffect> holder() {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this);
    }

    // ------------------------------------------------------------------ onset

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        if (entity.level() instanceof ServerLevel level) {
            STATES.put(entity, State.fresh(level.getGameTime(), entity.getRandom()));
            sound(level, entity, ModSounds.SHIMMER_ONSET.get(), 2.0F, 1.0F);
            sound(level, entity, ModSounds.SHIMMER_MUSIC.get(), 2.5F, 1.0F);
            ShimmerBurstEntity.spawn(level, entity.position(), ShimmerBurstEntity.Kind.ONSET);
        }
    }

    // ------------------------------------------------------------------ every tick

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        int healInterval = Math.max(1, 20 >> amplifier);
        if (entity.tickCount % healInterval == 0 && entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }
        grow(entity);

        MobEffectInstance instance = entity.getEffect(this.holder());
        boolean infinite = instance != null && instance.isInfiniteDuration();
        int remaining = instance == null ? 0 : instance.getDuration();
        long now = level.getGameTime();
        RandomSource random = entity.getRandom();
        State state = STATES.computeIfAbsent(entity, e -> State.fresh(now, random));

        if (!infinite && remaining <= 1) {
            if (!state.ended) {
                state.ended = true;
                sound(level, entity, ModSounds.SHIMMER_END.get(), 1.5F, 1.0F);
                ShimmerBurstEntity.spawn(level, entity.position(), ShimmerBurstEntity.Kind.END);
            }
            return true;
        }
        if (!infinite && remaining < 60) {
            return true; // calm down before the end
        }

        if (now >= state.nextLurch && canLurch(entity)) {
            lurch(level, entity, random);
            state.nextLurch = now + (70 + random.nextInt(90)) / (1 + amplifier);
        }
        if (now >= state.nextBlast) {
            blast(level, entity, random, amplifier);
            state.nextBlast = now + 100 + random.nextInt(100);
        }
        if (now >= state.nextScream) {
            sound(level, entity, ModSounds.SHIMMER_SCREAM.get(), 1.4F, 0.9F + random.nextFloat() * 0.25F);
            state.nextScream = now + 280 + random.nextInt(180);
        }
        if (now >= state.nextBlackout && (infinite || remaining > 160)) {
            blackout(level, entity);
            state.nextBlackout = now + 600 + random.nextInt(400);
        }
        return true;
    }

    private static void grow(LivingEntity entity) {
        AttributeInstance scale = entity.getAttribute(Attributes.SCALE);
        if (scale == null) {
            return;
        }
        AttributeModifier current = scale.getModifier(SCALE_ID);
        double amount = current == null ? 0.0 : current.amount();
        if (current == null || amount < MAX_SCALE_BONUS) {
            double next = Math.min(MAX_SCALE_BONUS, amount + GROW_PER_TICK);
            scale.addOrUpdateTransientModifier(new AttributeModifier(SCALE_ID, next, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static boolean canLurch(LivingEntity entity) {
        if (!entity.onGround() || entity.isPassenger() || entity.isSleeping()) {
            return false;
        }
        return !(entity instanceof Player player) || (!player.getAbilities().flying && !player.isSpectator());
    }

    /** The body is thrown a few steps in a random direction, leaving glitch glyphs behind. */
    private static void lurch(ServerLevel level, LivingEntity entity, RandomSource random) {
        Vec3 from = entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
        double angle = random.nextDouble() * Mth.TWO_PI;
        double strength = 0.55 + random.nextDouble() * 0.35;
        entity.push(Math.cos(angle) * strength, 0.18, Math.sin(angle) * strength);
        entity.syncVelocity = true; // players simulate their own movement: send it to them too
        sound(level, entity, ModSounds.SHIMMER_GLITCH.get(), 1.0F, 0.85F + random.nextFloat() * 0.3F);
        ShimmerBurstEntity.spawn(level, from, ShimmerBurstEntity.Kind.GLITCH);
    }

    /** Explosions around (not on) the drinker. The drinker is the source, so it is never hurt; blocks are untouched. */
    private static void blast(ServerLevel level, LivingEntity entity, RandomSource random, int amplifier) {
        Holder<SoundEvent> blastSound = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.SHIMMER_BLAST.get());
        int count = 1 + (random.nextFloat() < 0.35F ? 1 : 0) + Math.min(amplifier, 2);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double distance = 3.2 + random.nextDouble() * 2.8;
            double x = entity.getX() + Math.cos(angle) * distance;
            double y = entity.getY() + random.nextDouble() * 1.2;
            double z = entity.getZ() + Math.sin(angle) * distance;
            level.explode(entity, null, null, x, y, z, 2.0F + 0.4F * amplifier, false, Level.ExplosionInteraction.NONE,
                    ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, BLAST_PARTICLES, blastSound);
            ShimmerBurstEntity.spawn(level, new Vec3(x, y, z), ShimmerBurstEntity.Kind.BLAST);
        }
    }

    /** Consciousness slips: a moment of blindness, heavy limbs and a spinning head. */
    private static void blackout(ServerLevel level, LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false, true));
        entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 3, false, false, true));
        entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160, 0, false, false, true));
        sound(level, entity, ModSounds.SHIMMER_BLACKOUT.get(), 1.0F, 1.0F);
    }

    private static void sound(ServerLevel level, LivingEntity entity, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, entity.getSoundSource(), volume, pitch);
    }

    // ------------------------------------------------------------------ removal

    @Override
    public void removeAttributeModifiers(AttributeMap attributes) {
        super.removeAttributeModifiers(attributes);
        AttributeInstance scale = attributes.getInstance(Attributes.SCALE);
        if (scale != null) {
            scale.removeModifier(SCALE_ID);
        }
    }
}
