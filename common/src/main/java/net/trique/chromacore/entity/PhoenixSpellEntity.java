package net.trique.chromacore.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModMobEffects;
import net.trique.chromacore.registry.ModSounds;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

import static net.trique.chromacore.entity.PhoenixSpellTimeline.*;

/**
 * The Phoenix Wand spell. The moment it is cast the caster gets Phoenix and every friend within
 * {@link PhoenixSpellTimeline#EFFECT_RADIUS} blocks (players and every mob that is not a monster) is listed,
 * nearest first. A spinning sigil flies from the wand to each target, with the next launch triggered at
 * the previous flight's halfway point. It gives the target Phoenix on arrival. The spell ends after the
 * last sigil lands.
 * <p>
 * While it runs, a phoenix circle and flame cross spin under the caster's feet (it follows them), popping in at
 * the cast and shrinking away at the end. Its age comes from the synced start time.
 */
public class PhoenixSpellEntity extends Entity {

    private static final EntityDataAccessor<Long> START_TIME =
            SynchedEntityData.defineId(PhoenixSpellEntity.class, EntityDataSerializers.LONG);
    /** Game time the spell finished (-1 while it runs): the circle shrinks away from then. */
    private static final EntityDataAccessor<Long> END_TIME =
            SynchedEntityData.defineId(PhoenixSpellEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> OWNER =
            SynchedEntityData.defineId(PhoenixSpellEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> LAST_DISPATCH =
            SynchedEntityData.defineId(PhoenixSpellEntity.class, EntityDataSerializers.LONG);

    /** Phoenix palette, darkest to lightest, taken from the circle texture. */
    public static final int[] PALETTE = {0x6D1402, 0x9F2004, 0xCC3E08, 0xF26A1F, 0xFEC15C, 0xFCE7BD};

    /** Ticks the circle takes to shrink away once the spell is over. */
    public static final int OUTRO_TICKS = 10;

    private @Nullable UUID ownerId;
    /** Server: friends still waiting for their sigil, nearest first. */
    private final Deque<LivingEntity> queue = new ArrayDeque<>();
    private final List<PhoenixBoltEntity> inFlight = new ArrayList<>();
    private @Nullable PhoenixBoltEntity lastBolt;
    private InteractionHand castingHand = InteractionHand.MAIN_HAND;
    private int sent;
    private boolean clientCast;

    public PhoenixSpellEntity(EntityType<? extends PhoenixSpellEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static void cast(ServerLevel level, LivingEntity caster) {
        PhoenixSpellEntity spell = new PhoenixSpellEntity(ModEntities.PHOENIX_SPELL.get(), level);
        spell.snapTo(caster.getX(), caster.getY(), caster.getZ(), caster.getYRot(), 0.0F);
        spell.ownerId = caster.getUUID();
        spell.castingHand = caster.getUsedItemHand();
        spell.entityData.set(START_TIME, level.getGameTime());
        spell.entityData.set(OWNER, caster.getId());

        // the caster first, at once; then everyone else, nearest first
        caster.addEffect(new MobEffectInstance(ModMobEffects.holder(ModMobEffects.PHOENIX), EFFECT_TICKS, 0, false, true, true), caster);
        PhoenixBoltEntity.burst(level, caster);
        spell.queue.addAll(friendsAround(level, caster));
        level.addFreshEntity(spell);

        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), ModSounds.PHOENIX_SPELL_IGNITE.get(), SoundSource.PLAYERS, 1.5F, 1.1F);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), ModSounds.PHOENIX_SPELL_BLAZE.get(), SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    /** Players and non-hostile mobs within the radius (never the caster), nearest first. */
    private static List<LivingEntity> friendsAround(ServerLevel level, LivingEntity caster) {
        double r = EFFECT_RADIUS;
        AABB area = caster.getBoundingBox().inflate(r);
        List<LivingEntity> friends = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != caster && canBeReborn(e) && e.distanceToSqr(caster) <= r * r));
        friends.sort(Comparator.comparingDouble(e -> e.distanceToSqr(caster)));
        return friends;
    }

    /** Players and every mob that is not a monster (animals, villagers, golems, pets...). */
    private static boolean canBeReborn(LivingEntity e) {
        if (!e.isAlive() || e.isSpectator()) {
            return false;
        }
        return e instanceof Player || (e instanceof Mob && !(e instanceof Enemy));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START_TIME, -1L);
        builder.define(END_TIME, -1L);
        builder.define(OWNER, -1);
        builder.define(LAST_DISPATCH, -1L);
    }

    public float getSpellAge(float partialTicks) {
        long start = this.entityData.get(START_TIME);
        if (start < 0L) {
            return this.tickCount + partialTicks;
        }
        return (float) (this.level().getGameTime() - start) + partialTicks;
    }

    /** Ticks since the spell finished (negative while it runs). */
    public float getOutroAge(float partialTicks) {
        long end = this.entityData.get(END_TIME);
        if (end < 0L) {
            return -1.0F;
        }
        return (float) (this.level().getGameTime() - end) + partialTicks;
    }

    public float getDispatchAge(float partialTicks) {
        long start = this.entityData.get(LAST_DISPATCH);
        return start < 0L ? -1.0F : (float) (this.level().getGameTime() - start) + partialTicks;
    }

    private @Nullable Entity owner() {
        return this.level().getEntity(this.entityData.get(OWNER));
    }

    @Override
    public void tick() {
        super.tick();
        Entity owner = this.owner();
        // the circle stays under the caster's feet
        if (owner != null && owner.isAlive()) {
            this.setPos(owner.getX(), owner.getY(), owner.getZ());
        }
        if (this.level() instanceof ServerLevel server) {
            this.serverTick(server, owner);
        } else if (!this.clientCast) {
            this.clientCast = true;
            this.castParticles();
        }
    }

    private void serverTick(ServerLevel server, @Nullable Entity owner) {
        long end = this.entityData.get(END_TIME);
        if (end >= 0L) {
            if (server.getGameTime() - end >= OUTRO_TICKS) {
                this.discard();
            }
            return;
        }
        if (!(owner instanceof LivingEntity caster) || !caster.isAlive()) {
            this.finish(server);
            return;
        }
        if (this.lastBolt == null || this.lastBolt.isRemoved() || this.lastBolt.hasReachedHalfway()) {
            LivingEntity target;
            while ((target = this.queue.pollFirst()) != null) {
                if (!canBeReborn(target) || target.level() != server) {
                    continue;
                }
                PhoenixBoltEntity bolt = PhoenixBoltEntity.launch(server, wandTip(caster, this.castingHand), target, caster);
                this.lastBolt = bolt;
                this.inFlight.add(bolt);
                this.entityData.set(LAST_DISPATCH, server.getGameTime());
                // a rising whoosh, a little higher for every sigil
                server.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BLAZE_SHOOT,
                        SoundSource.PLAYERS, 0.7F, Math.min(2.0F, 1.0F + 0.06F * this.sent));
                this.sent++;
                break;
            }
        }
        this.inFlight.removeIf(Entity::isRemoved);
        if (this.queue.isEmpty() && this.inFlight.isEmpty()) {
            this.finish(server);
        }
    }

    private void finish(ServerLevel server) {
        this.entityData.set(END_TIME, server.getGameTime());
    }

    /** Roughly where the wand's tip is: in front of the caster, on the side of the hand holding it. */
    private static Vec3 wandTip(LivingEntity caster, InteractionHand hand) {
        Vec3 look = caster.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
        right = right.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
        boolean rightHand = (hand == InteractionHand.MAIN_HAND) == (caster.getMainArm() == HumanoidArm.RIGHT);
        return caster.getEyePosition()
                .add(look.scale(0.8))
                .add(right.scale(rightHand ? 0.35 : -0.35))
                .add(0.0, -0.25, 0.0);
    }

    // ---------------------------------------------------------------- client

    /** A puff of fire and phoenix dust around the caster as the spell starts. */
    private void castParticles() {
        Level level = this.level();
        RandomSource random = this.random;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        for (int i = 0; i < 40; i++) {
            double a = i / 40.0 * Mth.TWO_PI;
            double speed = 0.25 + random.nextDouble() * 0.1;
            level.addParticle(ParticleTypes.FLAME, x, y + 0.1, z, Math.cos(a) * speed, 0.02, Math.sin(a) * speed);
        }
        for (int i = 0; i < 30; i++) {
            double a = random.nextDouble() * Mth.TWO_PI;
            double r = random.nextDouble() * 1.5;
            level.addParticle(new DustParticleOptions(PALETTE[2 + random.nextInt(PALETTE.length - 2)], 1.5F),
                    x + Math.cos(a) * r, y + 0.2 + random.nextDouble() * 2.0, z + Math.sin(a) * r, 0.0, 0.1, 0.0);
        }
    }

    // ---------------------------------------------------------------- misc entity behaviour

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return distanceSqr < 128.0 * 128.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.ownerId = input.read("Owner", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (this.ownerId != null) {
            output.store("Owner", UUIDUtil.CODEC, this.ownerId);
        }
    }
}
