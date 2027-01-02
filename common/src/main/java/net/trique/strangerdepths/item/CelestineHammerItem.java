package net.trique.strangerdepths.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.entity.CelestineBlastEntity;
import net.trique.strangerdepths.entity.CelestineOrbEntity;
import net.trique.strangerdepths.entity.CelestineSpellEntity;
import net.trique.strangerdepths.registry.ModItems;
import net.trique.strangerdepths.registry.ModSounds;
import net.trique.strangerdepths.util.HandPosition;

/**
 * Celestine Hammer, a weapon with two uses. Both are paid in Celestine Shards from the inventory (none in creative).
 * <ul>
 *   <li>Right click (hold): the hammer is drawn back like a bow and gathers power for {@link #CHARGE_TICKS} ticks
 *   (a second and a half) with a rising charge sound and celestine light drawn into its head; the moment it is full it
 *   fires itself, launching a big celestine orb straight where the wielder is looking. Letting go before that
 *   cancels the shot. One shard per orb; without a shard it does not start.</li>
 *   <li>Left click: a {@link #ATTACK_DAMAGE}-damage melee hit. Every enemy hit takes one shard and, if one was
 *   paid, quakes around itself like a small orb blast centred on it, at a quarter of the orb's scale.
 *   The wielder is never thrown by their own quake.</li>
 * </ul>
 * An orb or a melee hit wears it by one point. Held like a sword; only while charging is it held like a drawn bow (see the item model).
 */
public class CelestineHammerItem extends Item {

    public static final int CHARGE_TICKS = 30;
    /** Stretches the 1.1 second charge sound over the whole charge. */
    private static final float CHARGE_PITCH = 0.75F;
    private static final int COOLDOWN_TICKS = 40;
    /** Melee damage shown on the tooltip (the player's base 1 plus 4). */
    public static final float ATTACK_DAMAGE = 5.0F;
    /** Heavy swing: 1 attack per second. */
    private static final float ATTACK_SPEED = 1.0F;
    /** The quake around each enemy hit, next to the orb's blast. */
    private static final float QUAKE_SCALE = 0.25F;

    public CelestineHammerItem(Properties properties) {
        super(properties.attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ATTACK_DAMAGE - 1.0F,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ATTACK_SPEED - 4.0F,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build())
                // makes every melee hit cost one point of durability, like a sword
                .component(DataComponents.WEAPON, new Weapon(1)));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(attacker.level() instanceof ServerLevel server)) {
            return;
        }
        if (attacker instanceof Player player && !ItemFuel.consume(player, ModItems.CELESTINE_SHARD.get())) {
            return;
        }
        Vec3 center = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        CelestineBlastEntity.detonate(server, center, QUAKE_SCALE, attacker);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!ItemFuel.has(player, ModItems.CELESTINE_SHARD.get())) {
            if (!level.isClientSide()) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 0.8F, 1.6F);
            }
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.CELESTINE_HAMMER_CHARGE.get(), SoundSource.PLAYERS, 1.0F, CHARGE_PITCH);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CHARGE_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // drawn back towards the wielder, like a bow being pulled
        return ItemUseAnimation.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            this.chargeParticles(level, user, CHARGE_TICKS - ticksRemaining);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server) {
            if (user instanceof Player player && !ItemFuel.consume(player, ModItems.CELESTINE_SHARD.get())) {
                return stack;
            }
            CelestineOrbEntity.launch(server, user);
            level.playSound(null, user.getX(), user.getY(), user.getZ(),
                    ModSounds.CELESTINE_HAMMER_FIRE.get(), SoundSource.PLAYERS, 1.2F, 0.95F + user.getRandom().nextFloat() * 0.1F);
            if (user instanceof Player player) {
                if (!player.isCreative()) {
                    player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                }
                player.awardStat(Stats.ITEM_USED.get(this));
                stack.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
            }
            user.swing(user.getUsedItemHand(), SwingAnimation.DEFAULT, true);
        }
        return stack;
    }

    /** Celestine light drawn in towards the drawn-back hammer head, faster as the charge fills. */
    private void chargeParticles(Level level, LivingEntity user, int ticksUsing) {
        RandomSource random = user.getRandom();
        Vec3 head = HandPosition.fromEyes(user, 0.75, 0.2 * HandPosition.side(user, user.getUsedItemHand()), -0.1);
        float charge = (float) ticksUsing / CHARGE_TICKS;
        int count = 2 + Math.round(charge * 4);
        for (int i = 0; i < count; i++) {
            Vec3 n = new Vec3(random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5).normalize();
            double r = 1.0 + random.nextDouble() * 0.6;
            Vec3 p = head.add(n.scale(r));
            double speed = 0.12 + charge * 0.12;
            level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, -n.x * r * speed, -n.y * r * speed, -n.z * r * speed);
        }
        int color = CelestineSpellEntity.PALETTE[2 + random.nextInt(CelestineSpellEntity.PALETTE.length - 2)];
        level.addParticle(new DustParticleOptions(color, 1.0F + charge), head.x, head.y, head.z, 0.0, 0.0, 0.0);
    }
}
