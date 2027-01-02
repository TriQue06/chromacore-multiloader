package net.trique.strangerdepths.item;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** The Shimmer Capsule in the Curios {@code capsule} slot. */
public class CurioShimmerCapsuleItem extends ShimmerCapsuleItem implements ICurioItem {

    public CurioShimmerCapsuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return context.identifier().equals("capsule");
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        wornTick(context.entity(), stack, context.cosmetic());
    }
}
