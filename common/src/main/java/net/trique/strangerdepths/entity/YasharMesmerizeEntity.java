package net.trique.strangerdepths.entity;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.registry.ModEntities;
import net.trique.strangerdepths.registry.ModMobEffects;
import net.trique.strangerdepths.registry.ModSounds;
import net.trique.strangerdepths.util.Easing;
import org.jspecify.annotations.Nullable;

/**
 * What follows someone who used a Yashar Eye. For one second it is the eye above their head, which rises, spins and
 * trembles; then it bursts and gives its host Yashar Mesmerize. From then on it is invisible, but as long as it is there
 * the host glows like a Yashar Eye and captivates everyone who sees them: mobs by {@link #findBearerSeenBy}, players by
 * {@code client.YasharGaze}.
 */
public class YasharMesmerizeEntity extends SpellEntity {

    /** The eye bursts after this many ticks. */
    public static final int BURST_TICK = 20;
    private static final int RISE_TICKS = 10;
    private static final int EFFECT_DURATION = 20 * 30;
    /** How far away mobs are captivated, in blocks. */
    private static final double MOB_RANGE = 16.0;

    /** Mobs that keep their mind: bosses and Yashar Eyes. */
    private static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "yashar_mesmerize_immune"));
    private static final int[] PALETTE = {0x147F59, 0x229C68, 0x37BF79, 0x4CD94A, 0x67E589, 0xBFF9A9};

    private static final EntityDataAccessor<Integer> HOST_ID =
            SynchedEntityData.defineId(YasharMesmerizeEntity.class, EntityDataSerializers.INT);

    /** On the server: the burst eye of every bearer. */
    private static final Map<UUID, YasharMesmerizeEntity> EYES = new ConcurrentHashMap<>();

    private boolean burst;

    public YasharMesmerizeEntity(EntityType<? extends YasharMesmerizeEntity> type, Level level) {
        super(type, level);
    }

    /** Throws an eye up above the host. */
    public static void cast(ServerLevel level, LivingEntity host) {
        spawn(level, host, 0);
    }

    /** Gives a bearer of the effect their eye, already burst, unless they have one. */
    public static void attach(ServerLevel level, LivingEntity host) {
        YasharMesmerizeEntity existing = EYES.get(host.getUUID());
        if (existing == null || existing.isRemoved() || existing.level() != level) {
            YasharMesmerizeEntity eye = spawn(level, host, BURST_TICK);
            eye.burst = true;
            EYES.put(host.getUUID(), eye);
        }
    }

    private static YasharMesmerizeEntity spawn(ServerLevel level, LivingEntity host, int age) {
        YasharMesmerizeEntity eye = new YasharMesmerizeEntity(ModEntities.YASHAR_MESMERIZE.get(), level);
        eye.setPos(host.position());
        eye.entityData.set(HOST_ID, host.getId());
        eye.startSpell(age);
        level.addFreshEntity(eye);
        return eye;
    }

    /** The bearer this mob has to stare at, if it sees one. */
    @Nullable
    public static LivingEntity findBearerSeenBy(Mob mob) {
        if (EYES.isEmpty() || mob.is(IMMUNE)) {
            return null;
        }
        for (YasharMesmerizeEntity eye : EYES.values()) {
            LivingEntity host = eye.level() == mob.level() && !eye.isRemoved() ? eye.getHost() : null;
            if (host != null && host != mob && host.isAlive() && mob.closerThan(host, MOB_RANGE)
                    && !mob.hasIndirectPassenger(host) && mob.hasLineOfSight(host)) {
                return host;
            }
        }
        return null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HOST_ID, -1);
    }

    @Nullable
    public LivingEntity getHost() {
        return this.level().getEntity(this.entityData.get(HOST_ID)) instanceof LivingEntity living ? living : null;
    }

    /** Whether the eye has burst and its host captivates everyone. */
    public boolean isMesmerizing() {
        return this.getSpellAge(0.0F) >= BURST_TICK;
    }

    /** How high above the host's feet the light is: at the eye, and after the burst at the middle of the body. */
    public static float lightHeight(LivingEntity host, float age) {
        return age < BURST_TICK ? heightAbove(host, age) : host.getBbHeight() * 0.5F;
    }

    /** How high above the host's feet the middle of the eye is. */
    public static float heightAbove(LivingEntity host, float age) {
        float hand = host.getBbHeight() * 0.7F;
        float top = host.getBbHeight() + 1.2F;
        return hand + (top - hand) * Easing.outCubic(Easing.progress(age, 0.0F, RISE_TICKS));
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity host = this.getHost();
        if (host != null) {
            this.setPos(host.position());
        }
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (host == null || !host.isAlive()) {
            this.discard();
        } else if (!this.burst) {
            if (this.isMesmerizing()) {
                this.burst(level, host);
            }
        } else if (!host.hasEffect(ModMobEffects.holder(ModMobEffects.YASHAR_MESMERIZE))) {
            this.discard();
        }
    }

    private void burst(ServerLevel level, LivingEntity host) {
        this.burst = true;
        YasharMesmerizeEntity previous = EYES.put(host.getUUID(), this);
        if (previous != null) {
            previous.discard();
        }
        host.addEffect(new MobEffectInstance(ModMobEffects.holder(ModMobEffects.YASHAR_MESMERIZE), EFFECT_DURATION));

        Vec3 center = host.position().add(0.0, heightAbove(host, BURST_TICK), 0.0);
        for (int i = 0; i < 60; i++) {
            Vec3 at = center.add(randomDirection(this.random).scale(0.3 + this.random.nextDouble() * 1.2));
            level.sendParticles(new DustParticleOptions(brightColor(PALETTE, this.random), 1.4F), at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        level.playSound(null, center.x, center.y, center.z, SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.5F, 0.8F);
        level.playSound(null, center.x, center.y, center.z, ModSounds.YASHARIUM_SPELL_BURST.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        EYES.values().remove(this);
    }
}
