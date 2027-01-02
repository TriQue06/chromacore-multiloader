package net.trique.strangerdepths.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.trique.strangerdepths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** The Yashar Visor in the Curios {@code head} slot. */
public class CurioYasharVisorItem extends YasharVisorItem implements ICurioItem {

    public CurioYasharVisorItem(Properties properties) {
        super(properties);
    }

    /** Whether {@code entity} has a visor in its (non-cosmetic) head slot. */
    public static boolean isWorn(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(stack -> stack.is(ModItems.YASHAR_VISOR.get()), "strangerdepths:worn_yashar_visor"))
                .isPresent();
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return context.identifier().equals("head");
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        wornTick(context.entity(), stack);
    }
}
