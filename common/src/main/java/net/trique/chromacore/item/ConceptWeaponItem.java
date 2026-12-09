package net.trique.chromacore.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.chromacore.entity.ConceptBurstEntity;
import net.trique.chromacore.registry.ModSounds;

/**
 * Concept Weapon (working name), the Celestine Hammer's golden counterpart. Hold right click: the weapon is raised
 * overhead and gathers golden light around the wielder for {@link #CHARGE_TICKS} ticks (one second) with a rising
 * charge sound; the moment it is full it fires itself: a big yellow energy sphere swells out of the wielder in a
 * fraction of a second and hurls everything else out of it, hurting what lives (see {@link ConceptBurstEntity}).
 * Letting go before that cancels it. Hits like the hammer in melee.
 */
public class ConceptWeaponItem extends Item {

    public static final int CHARGE_TICKS = 20;
    private static final int COOLDOWN_TICKS = 60;
    private static final float ATTACK_DAMAGE = 5.0F;
    private static final float ATTACK_SPEED = 1.0F;

    public ConceptWeaponItem(Properties properties) {
        super(properties.attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ATTACK_DAMAGE - 1.0F,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ATTACK_SPEED - 4.0F,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.CELESTINE_HAMMER_CHARGE.get(), SoundSource.PLAYERS, 1.0F, 1.3F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CHARGE_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // raised overhead, like a trident being readied
        return ItemUseAnimation.SPEAR;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            chargeParticles(level, user, CHARGE_TICKS - ticksRemaining);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server) {
            ConceptBurstEntity.cast(server, user);
            if (user instanceof Player player) {
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                player.awardStat(Stats.ITEM_USED.get(this));
            }
            user.swing(user.getUsedItemHand(), SwingAnimation.DEFAULT, true);
        }
        return stack;
    }

    /** Golden light drawn in towards the wielder from all around, faster and denser as the charge fills. */
    private static void chargeParticles(Level level, LivingEntity user, int ticksUsing) {
        RandomSource random = user.getRandom();
        float charge = (float) ticksUsing / CHARGE_TICKS;
        Vec3 center = user.position().add(0.0, user.getBbHeight() * 0.5, 0.0);
        int count = 2 + Math.round(charge * 5);
        for (int i = 0; i < count; i++) {
            Vec3 n = new Vec3(random.nextGaussian(), random.nextGaussian() * 0.6, random.nextGaussian()).normalize();
            double r = 2.5 + random.nextDouble() * 1.5;
            Vec3 p = center.add(n.scale(r));
            double speed = 0.1 + charge * 0.12;
            int color = ConceptBurstEntity.PALETTE[2 + random.nextInt(ConceptBurstEntity.PALETTE.length - 2)];
            level.addParticle(new DustParticleOptions(color, 1.0F + charge), p.x, p.y, p.z, 0.0, 0.0, 0.0);
            if (i % 2 == 0) {
                level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, -n.x * r * speed, -n.y * r * speed, -n.z * r * speed);
            }
        }
    }
}
