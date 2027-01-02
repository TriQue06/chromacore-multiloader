package net.trique.strangerdepths.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.trique.strangerdepths.util.HandPosition;

/**
 * A wand that is held to cast. While right click is held the arm draws a spiral ({@link WandSpiral}) for
 * {@link #CHANNEL_TICKS} ticks, then the spell is cast. Letting go early cancels it. Outside creative
 * every cast burns one {@link #fuel}, wears the wand by one point and starts a cooldown.
 */
public abstract class WandItem extends Item {

    public static final int CHANNEL_TICKS = 32;

    private final int cooldownTicks;

    protected WandItem(Properties properties, int cooldownTicks) {
        super(properties);
        this.cooldownTicks = cooldownTicks;
    }

    /** The item one cast burns. */
    protected abstract Item fuel();

    protected abstract void cast(ServerLevel level, LivingEntity caster);

    protected abstract SoundEvent channelSound();

    /** Played when the player cannot pay. */
    protected abstract void playFailSound(Level level, Player player);

    /** Client: what trails behind the wand's tip while it draws the spiral. */
    protected abstract void tipParticles(Level level, LivingEntity user, Vec3 tip, int ticksUsing);

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!ItemFuel.has(player, this.fuel())) {
            if (!level.isClientSide()) {
                this.playFailSound(level, player);
            }
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), this.channelSound(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CHANNEL_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // the arm motion is custom: see HumanoidModelMixin and FirstPersonHandsAndItemsRendererMixin
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (level.isClientSide()) {
            int ticksUsing = CHANNEL_TICKS - ticksRemaining;
            float progress = WandSpiral.progress(ticksUsing);
            double side = 0.35 * HandPosition.side(user, user.getUsedItemHand());
            Vec3 tip = HandPosition.fromEyes(user, 0.9,
                    side + WandSpiral.x(progress) * 0.9, -0.15 + WandSpiral.y(progress) * 0.9);
            this.tipParticles(level, user, tip, ticksUsing);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return stack;
        }
        if (user instanceof Player player && !ItemFuel.consume(player, this.fuel())) {
            return stack;
        }
        this.cast(serverLevel, user);
        if (user instanceof Player player) {
            if (!player.isCreative()) {
                player.getCooldowns().addCooldown(stack, this.cooldownTicks);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            stack.hurtAndBreak(1, player, user.getUsedItemHand().asEquipmentSlot());
        }
        user.swing(user.getUsedItemHand(), SwingAnimation.DEFAULT, true);
        return stack;
    }
}
