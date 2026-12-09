package net.trique.chromacore.item;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.trique.chromacore.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Yashar Visor, worn in the Curios head slot (not the helmet slot) and drawn on the head in 3D. While it is worn
 * its wearer sees ores, chests and other valuables through walls in yasharium green (see
 * {@code client.YasharSightRenderer}), like Mythic Upgrades' Spelunker effect.
 */
public class YasharVisorItem extends Item implements GeoItem, ICurioItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public YasharVisorItem(Properties properties) {
        super(properties);
        GeoItem.registerSyncedAnimatable(this);
    }

    /** Whether {@code entity} has a visor in its (non-cosmetic) head slot. */
    public static boolean isWorn(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(stack -> stack.is(ModItems.YASHAR_VISOR.get()), "chromacore:worn_yashar_visor"))
                .isPresent();
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return context.identifier().equals("head");
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        // the renderer finds the stack by this id (cosmetic copies too)
        if (context.entity().level() instanceof ServerLevel level && context.entity() instanceof Player) {
            GeoItem.getOrAssignId(stack, level);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
