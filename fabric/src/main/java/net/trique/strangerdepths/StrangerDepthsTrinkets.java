package net.trique.strangerdepths;

import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.trique.strangerdepths.item.ShimmerCapsuleItem;
import net.trique.strangerdepths.item.YasharVisorItem;
import net.trique.strangerdepths.registry.ModItems;

/**
 * The wearable items in Trinkets slots, as Curios has them on NeoForge: the Shimmer Capsule in
 * {@code offhand/capsule} (this mod's own slot) and the Yashar Visor in {@code head/face}. Which slot takes which
 * item is set by the {@code trinkets:offhand/capsule} and {@code trinkets:head/face} item tags.
 */
public final class StrangerDepthsTrinkets {

    private StrangerDepthsTrinkets() {
    }

    /** After the items are registered. */
    public static void init() {
        TrinketCallback.setCallback(ModItems.SHIMMER_CAPSULE.get(), new TrinketCallback() {
            @Override
            public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity wearer) {
                if (stack.getItem() instanceof ShimmerCapsuleItem capsule) {
                    capsule.wornTick(wearer, stack, slot.cosmetic());
                }
            }
        });
        TrinketCallback.setCallback(ModItems.YASHAR_VISOR.get(), new TrinketCallback() {
            @Override
            public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity wearer) {
                if (stack.getItem() instanceof YasharVisorItem visor) {
                    visor.wornTick(wearer, stack);
                }
            }
        });
    }

    /** Whether {@code entity} has a visor in a slot. */
    public static boolean isVisorWorn(LivingEntity entity) {
        return TrinketsApi.getAttachment(entity).isEquipped(ModItems.YASHAR_VISOR.get());
    }
}
