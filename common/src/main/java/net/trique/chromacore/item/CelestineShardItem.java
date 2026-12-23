package net.trique.chromacore.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Crafting material and fuel for Celestine equipment. */
public class CelestineShardItem extends Item {

    public CelestineShardItem(Properties props) {
        super(props);
    }

    /** Whether {@code player} can pay one shard: creative players always can. */
    public static boolean hasShard(Player player) {
        return player.getAbilities().instabuild || !findShard(player).isEmpty();
    }

    /** Takes one shard from {@code player}'s inventory (nothing in creative); false if there was none. */
    public static boolean consumeShard(Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        ItemStack shard = findShard(player);
        if (shard.isEmpty()) {
            return false;
        }
        shard.shrink(1);
        return true;
    }

    static ItemStack findShard(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof CelestineShardItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
