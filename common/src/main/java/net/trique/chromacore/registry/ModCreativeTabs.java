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

    public static final Supplier<CreativeModeTab> CHROMACORE = Services.REGISTRY.registerCreativeTab(
            "cave_test",
            Component.translatable("itemGroup." + Constants.MOD_ID + ".cave_test"),
            () -> new ItemStack(ModItems.LEPIDOLITE.get()),
            List.of(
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
                    ModItems.CELESTINE_BLOCK,
                    ModItems.CELESTINE_SPIKE,
                    ModItems.CELESTINE_SHARD,
                    ModItems.AMBER_BLOCK,
                    ModItems.AMBER_CLUSTER,
                    ModItems.AMBER_SHARD,
                    ModItems.SHIMMER_DUST,
                    ModItems.SHIMMER
            ));

    public static void init() {
    }
}
