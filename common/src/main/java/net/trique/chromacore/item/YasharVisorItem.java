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

/**
 * Yashar Visor, worn in an accessory slot on the head (Curios on NeoForge, Trinkets on
 * Fabric; not the helmet slot) and drawn on the head in 3D. While it is worn
 * its wearer sees ores, chests and other valuables through walls in yasharium green (see
 * {@code client.sight.YasharSight}), like Mythic Upgrades' Spelunker effect.
 */
public class YasharVisorItem extends Item implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public YasharVisorItem(Properties properties) {
        super(properties);
        GeoItem.registerSyncedAnimatable(this);
    }

    /** Every tick for a worn stack: the renderer finds it by this id (cosmetic copies too). */
    public void wornTick(LivingEntity wearer, ItemStack stack) {
        if (wearer.level() instanceof ServerLevel level && wearer instanceof Player) {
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
