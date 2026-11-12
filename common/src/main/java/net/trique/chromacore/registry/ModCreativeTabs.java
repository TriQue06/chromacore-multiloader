package net.trique.chromacore.registry;

import net.trique.chromacore.Constants;
import net.trique.chromacore.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.function.Supplier;

public class ModCreativeTabs {

    /** The one Chromacore tab: cave blocks and plants, spell wands, then the Gemforged gear and gems. */
    public static final Supplier<CreativeModeTab> CHROMACORE = Services.REGISTRY.registerCreativeTab(
            "chromacore",
            Component.translatable("itemGroup." + Constants.MOD_ID + ".chromacore"),
            () -> new ItemStack(ModItems.CELESTINE_WAND.get()),
            List.of(
                    ModItems.SCORCHSTONE,
                    ModItems.SCORCHING_VINES,
                    ModItems.SCORCHING_POPPY,
                    ModItems.SCORCHING_SHRUB,
                    ModItems.PHOENIX_WAND,
                    ModItems.PHOENIXTONE,
                    ModItems.PHOENIXFIRE_STAFF,
                    ModItems.PHOENIXTONE_BLOCK,

                    ModItems.YASHARIUM_WAND,
                    ModItems.YASHARIUM_ORE,
                    ModItems.DEEPSLATE_YASHARIUM_ORE,
                    ModItems.YASHARIUM,
                    ModItems.YASHARIUM_BLOCK,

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
                    ModItems.SHIMMERBLOOM,
                    ModItems.SHIMMERBLOOM_FAN,
                    ModItems.PURPLE_MUSHROOM,
                    ModItems.PURPLE_MUSHROOM_BLOCK,
                    ModItems.PURPLE_MUSHROOM_STEM,
                    ModItems.SHIMMERLIGHT,
                    ModItems.SHIMMERING_VINES,
                    ModItems.SHIMMER_DUST,
                    ModItems.SHIMMER,

                    ModItems.CELESTINE_BLOCK,
                    ModItems.CELESTINE_SPIKE,
                    ModItems.CELESTINE_SHARD,
                    ModItems.CELESTINE_WAND,
                    ModItems.CELESTINE_HAMMER,
                    ModItems.GRAVITIUM_CLUSTER,
                    ModItems.GHOST_BOW,
                    ModItems.SHADOWSTEP_DAGGER,
                    ModItems.NYXITE,
                    ModItems.GRAVITIUM,
                    ModItems.GRAVITY_HORN,
                    ModItems.NYXITE_BLOCK,
                    ModItems.GRAVITIUM_BLOCK,

                    ModItems.ECHO_WAND,
                    ModItems.RANDOM_GEM_VEIN,
                    ModItems.DEEPSLATE_RANDOM_GEM_VEIN,
                    ModItems.VENOMYTE_BLOCK,
                    ModItems.PRISMYTE_BLOCK,
                    ModItems.VENOMFANG_BLADE,
                    ModItems.THUNDER_PRISM,
                    ModItems.VENOMYTE,
                    ModItems.PRISMYTE
            ));

    public static void init() {
    }
}
