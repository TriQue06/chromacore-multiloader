package net.trique.chromacore.item.gear;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.trique.chromacore.entity.ThunderPrismEntity;
import net.trique.chromacore.registry.ModItems;

public class ThunderPrismItem extends Item {

    public ThunderPrismItem(Properties props) {
        super(props.durability(250));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;

            boolean creative = player.getAbilities().instabuild;
            ItemStack chargeResource = findChargeResource(player);

            if (creative || !chargeResource.isEmpty()) {
                level.playSound(null, player.blockPosition(),
                        SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.9F,
                        0.6F + level.getRandom().nextFloat() * 0.2F);

                ThunderPrismEntity prism = new ThunderPrismEntity(
                        level,
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        player
                );
                level.addFreshEntity(prism);

                player.getCooldowns().addCooldown(stack, 20 * 40);

                if (!creative) {
                    chargeResource.shrink(1);
                    stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                }
            }
        }

        return InteractionResult.SUCCESS;
    }

    private ItemStack findChargeResource(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.PRISMYTE.get())) return s;
        }
        return ItemStack.EMPTY;
    }
}
