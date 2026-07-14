package net.trique.chromacore.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.registry.ModDamageTypes;
import net.trique.chromacore.registry.ModEntities;
import net.trique.chromacore.registry.ModItems;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AmberChargeEntity extends ThrowableItemProjectile {

    public static final float CHAIN_DAMAGE = 1.5F;
    public static final int MAX_CHAIN_TARGETS = 20;
    public static final double CHAIN_RADIUS = 5.0D;
    public static final float KNOCKBACK_STRENGTH = 0.4F;
    /** Arc boyunca ~ceyrek blokta bir kivilcim; nokta basina 2 partikul. */
    public static final double ARC_PARTICLE_STEP = 0.25D;
    /** Bir hedeften ayni anda en fazla kac hedefe ayrisabilir. */
    public static final int MAX_BRANCHES = 2;
    /** Zincir asamalari (dalga) arasindaki bekleme: 10 tick = 0.5 saniye. */
    public static final int WAVE_INTERVAL_TICKS = 10;

    private boolean chaining = false;
    private int waveDelay = 0;
    private int targetsHit = 0;
    private final Set<UUID> visited = new HashSet<>();
    private final List<LivingEntity> currentWave = new ArrayList<>();

    public AmberChargeEntity(EntityType<? extends AmberChargeEntity> type, Level level) {
        super(type, level);
    }

    public AmberChargeEntity(Level level, LivingEntity owner, ItemStack itemStack) {
        super(ModEntities.AMBER_CHARGE.get(), owner, level, itemStack);
    }

    public AmberChargeEntity(Level level, double x, double y, double z, ItemStack itemStack) {
        super(ModEntities.AMBER_CHARGE.get(), x, y, z, level, itemStack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.AMBER_SHARD.get();
    }

    @Override
    public void tick() {
        // Zincir modunda mermi sabitlenir; fizik ve carpisma kontrolu calismaz,
        // yalnizca 0.5 saniyede bir siradaki dalga islenir.
        if (this.chaining) {
            if (this.level() instanceof ServerLevel level && --this.waveDelay <= 0) {
                advanceWave(level);
                this.waveDelay = WAVE_INTERVAL_TICKS;
            }
            return;
        }

        super.tick();
        // Ucus izi: yogunlastirilmis turuncu/sari kivilcim + elektrik catirtisi.
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.WAX_ON,
                    this.getX(), this.getY(), this.getZ(),
                    4, 0.1, 0.1, 0.1, 0.02);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    this.getX(), this.getY(), this.getZ(),
                    2, 0.08, 0.08, 0.08, 0.05);
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (this.level() instanceof ServerLevel level) {
            burst(level);

            LivingEntity first;
            if (hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
                first = living;
            } else {
                first = findNearestTarget(level, hitResult.getLocation(), this.visited);
            }
            if (first != null) {
                // Ilk hedef aninda vurulur; sonraki dalgalar tick() icinde 0.5 sn arayla isler.
                this.visited.add(first.getUUID());
                this.targetsHit = 1;
                zap(level, first);
                this.currentWave.add(first);
                this.chaining = true;
                this.waveDelay = WAVE_INTERVAL_TICKS;
                this.setDeltaMovement(Vec3.ZERO);
                this.noPhysics = true;
                this.setInvisible(true);
            } else {
                this.discard();
            }
        }
    }

    /** Blok kirmayan gorsel patlama + yakindaki canlilara hafif itis. */
    private void burst(ServerLevel level) {
        Vec3 pos = this.position();
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 1.0F, 1.4F);

        AABB box = this.getBoundingBox().inflate(2.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this.getOwner())) {
            Vec3 push = entity.position().subtract(pos).normalize().scale(KNOCKBACK_STRENGTH);
            entity.push(push.x, KNOCKBACK_STRENGTH * 0.5, push.z);
        }
    }

    /**
     * Zincirin bir asamasini (dalgasini) isler: dalgadaki her hedeften, 5 blok
     * yaricapindaki en yakin ziyaret edilmemis en fazla {@link #MAX_BRANCHES}
     * hedefe ayni anda ayrisir. Asamalar arasi 0.5 sn ara tick() tarafindan
     * saglanir. Toplam 20 hedef sinirina ulasilinca veya yeni hedef kalmayinca
     * zincir biter ve mermi kaldirilir. Hasar azalmaz, visited seti sayesinde
     * akim ayni hedefe asla geri donmez.
     */
    private void advanceWave(ServerLevel level) {
        List<LivingEntity> nextWave = new ArrayList<>();

        outer:
        for (LivingEntity node : this.currentWave) {
            // Dugumun olmus olmasi zinciri durdurmaz: akim, oldugu son konumdan
            // yayilmaya devam eder (ilk hedef tek vurusta olse bile zincir baslar).
            for (int branch = 0; branch < MAX_BRANCHES; branch++) {
                if (this.targetsHit >= MAX_CHAIN_TARGETS) break outer;

                LivingEntity next = findNearestTarget(level, node.position(), this.visited);
                if (next == null) break;

                this.visited.add(next.getUUID());
                this.targetsHit++;
                drawArc(level, node.getEyePosition(), next.getEyePosition());
                zap(level, next);
                nextWave.add(next);
            }
        }

        this.currentWave.clear();
        this.currentWave.addAll(nextWave);
        if (this.currentWave.isEmpty() || this.targetsHit >= MAX_CHAIN_TARGETS) {
            this.discard();
        }
    }

    private void zap(ServerLevel level, LivingEntity target) {
        target.hurtServer(level, ModDamageTypes.source(level, ModDamageTypes.AMBER_CHARGE, this, this.getOwner()), CHAIN_DAMAGE);

        double resist = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        Vec3 away = target.position().subtract(this.position()).normalize().scale(KNOCKBACK_STRENGTH * (1.0 - resist));
        target.push(away.x, 0.1 * (1.0 - resist), away.z);

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                target.getX(), target.getY(0.5), target.getZ(),
                16, 0.35, 0.35, 0.35, 0.15);
        // Citirti: her sicramada hedefin uzerinde kisa, tiz bir yildirim darbesi.
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.NEUTRAL, 0.4F, 1.8F);
    }

    /**
     * Iki hedef arasindaki ark: dogru parcasi uzerinde sabit adimlarla ornekleme.
     * Segment basina en fazla ~10 partikul; 20 sicramalik zincirde bile toplam
     * paket sayisi dusuk kalir.
     */
    private void drawArc(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 diff = to.subtract(from);
        int steps = Math.max(1, (int) (diff.length() / ARC_PARTICLE_STEP));
        Vec3 step = diff.scale(1.0 / steps);
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.add(step.scale(i));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.02);
        }
    }

    private LivingEntity findNearestTarget(ServerLevel level, Vec3 from, Set<UUID> visited) {
        AABB search = AABB.ofSize(from, CHAIN_RADIUS * 2, CHAIN_RADIUS * 2, CHAIN_RADIUS * 2);
        Entity owner = this.getOwner();

        LivingEntity nearest = null;
        double nearestDistSq = CHAIN_RADIUS * CHAIN_RADIUS;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, search,
                e -> e.isAlive() && e != owner && !visited.contains(e.getUUID()))) {
            double distSq = candidate.position().distanceToSqr(from);
            if (distSq <= nearestDistSq) {
                nearestDistSq = distSq;
                nearest = candidate;
            }
        }
        return nearest;
    }
}
