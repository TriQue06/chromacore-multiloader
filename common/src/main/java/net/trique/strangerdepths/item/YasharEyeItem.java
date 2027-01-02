package net.trique.strangerdepths.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.trique.strangerdepths.entity.YasharMesmerizeEntity;

/** Yashar Eye: thrown up above the user's head, where it bursts and turns the user into a Yashar Eye for a while. */
public class YasharEyeItem extends Item {

    private static final int COOLDOWN_TICKS = 20 * 35;

    public YasharEyeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            YasharMesmerizeEntity.cast(server, player);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.7F);
            if (!player.hasInfiniteMaterials()) {
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
