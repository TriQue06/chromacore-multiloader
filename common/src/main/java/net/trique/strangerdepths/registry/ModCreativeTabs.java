package net.trique.strangerdepths.registry;

import java.util.function.Supplier;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.platform.Services;

public class ModCreativeTabs {

    /** The one Stranger Depths tab: cave blocks and plants, spell wands, then the gear and gems. */
    public static final Supplier<CreativeModeTab> STRANGER_DEPTHS = Services.REGISTRY.registerCreativeTab(
            "strangerdepths",
            Component.translatable("itemGroup." + Constants.MOD_ID + ".strangerdepths"),
            () -> new ItemStack(ModItems.CELESTINE_WAND.get()),
            List.of(
                    ModItems.SCORCHSTONE,
                    ModItems.SCORCHSTONE_STAIRS,
                    ModItems.SCORCHSTONE_SLAB,
                    ModItems.SCORCHSTONE_WALL,
                    ModItems.PHOENIXTONE_ORE,
                    ModItems.SCORCHING_VINES,
                    ModItems.SCORCHING_POPPY,
                    ModItems.SCORCHING_SHRUB,
                    ModItems.PHOENIX_WAND,
                    ModItems.PHOENIXTONE,
                    ModItems.PHOENIXTONE_BLOCK,

                    ModItems.YASHARIUM_ORE,
                    ModItems.YASHARITE,
                    ModItems.POLISHED_YASHARITE,
                    ModItems.YASHARITE_BRICKS,
                    ModItems.YASHARITE_STAIRS,
                    ModItems.YASHARITE_SLAB,
                    ModItems.YASHARITE_WALL,
                    ModItems.POLISHED_YASHARITE_STAIRS,
                    ModItems.POLISHED_YASHARITE_SLAB,
                    ModItems.POLISHED_YASHARITE_WALL,
                    ModItems.YASHARITE_BRICK_STAIRS,
                    ModItems.YASHARITE_BRICK_SLAB,
                    ModItems.YASHARITE_BRICK_WALL,
                    ModItems.YASHARIUM,
                    ModItems.YASHARIUM_BLOCK,
                    ModItems.YASHARIUM_LICHEN,
                    ModItems.YASHAR_EYE,
                    ModItems.YASHAR_EYE_SPAWN_EGG,

                    ModItems.CELESTINE_BLOCK,
                    ModItems.CELESTINE_SPIKE,
                    ModItems.CELESTINE_SHARD,
                    ModItems.CELESTINE_WAND,
                    ModItems.CELESTINE_HAMMER,
                    ModItems.CELESTINE_SHIELD,

                    ModItems.LEPIDOLITE,
                    ModItems.LEPIDOLITE_STAIRS,
                    ModItems.LEPIDOLITE_SLAB,
                    ModItems.LEPIDOLITE_WALL,
                    ModItems.POLISHED_LEPIDOLITE,
                    ModItems.POLISHED_LEPIDOLITE_STAIRS,
                    ModItems.POLISHED_LEPIDOLITE_SLAB,
                    ModItems.POLISHED_LEPIDOLITE_WALL,
                    ModItems.LEPIDOLITE_BRICKS,
                    ModItems.LEPIDOLITE_BRICK_STAIRS,
                    ModItems.LEPIDOLITE_BRICK_SLAB,
                    ModItems.LEPIDOLITE_BRICK_WALL,
                    ModItems.CHISELED_LEPIDOLITE,
                    ModItems.PURPLE_MUSHROOM,
                    ModItems.PURPLE_MUSHROOM_BLOCK,
                    ModItems.PURPLE_MUSHROOM_STEM,
                    ModItems.GLEAMING_VINES,
                    ModItems.SHIMMER,
                    ModItems.SHIMMER_CAPSULE,
                    ModItems.YASHAR_VISOR,
                    ModItems.SHIMMERBLOOM,
                    ModItems.SHIMMERBLOOM_FAN,
                    ModItems.SHIMMERLIGHT,
                    ModItems.SHIMMER_DUST,

                    ModItems.GRAVITIUM_CLUSTER,
                    ModItems.GHOST_BOW,
                    ModItems.GHOST_ARROW,
                    ModItems.SHADOWSTEP_DAGGER,
                    ModItems.GRAVITIUM,
                    ModItems.GRAVITIUM_BLOCK
            ));

    public static void init() {
    }
}
