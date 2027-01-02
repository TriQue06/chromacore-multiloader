package net.trique.strangerdepths.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Items that magic gear burns straight from the inventory. Creative players never need any. */
public final class ItemFuel {

    private ItemFuel() {
    }

    /** Whether the player can pay for one use. */
    public static boolean has(Player player, Item fuel) {
        return player.getAbilities().instabuild || !find(player, fuel).isEmpty();
    }

    /** Takes one (nothing in creative). Returns false if there was none. */
    public static boolean consume(Player player, Item fuel) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        ItemStack stack = find(player, fuel);
        if (stack.isEmpty()) {
            return false;
        }
        stack.shrink(1);
        return true;
    }

    private static ItemStack find(Player player, Item fuel) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(fuel)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
