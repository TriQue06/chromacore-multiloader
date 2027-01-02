package net.trique.strangerdepths.platform.services;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.trique.strangerdepths.item.ShimmerCapsuleItem;
import net.trique.strangerdepths.item.YasharVisorItem;

/** Registers the mod's content; Fabric and NeoForge each do this in their own way. */
public interface IRegistryHelper {

    /** The Shimmer Capsule; NeoForge returns its Curios version. */
    default Item createShimmerCapsule(Item.Properties properties) {
        return new ShimmerCapsuleItem(properties);
    }

    /** The Yashar Visor; NeoForge returns its Curios version. */
    default Item createYasharVisor(Item.Properties properties) {
        return new YasharVisorItem(properties);
    }

    <T extends Block> Supplier<T> registerBlock(String id, Supplier<T> block);

    <T extends Item> Supplier<T> registerItem(String id, Supplier<T> item);

    Supplier<CreativeModeTab> registerCreativeTab(String id, Component title, Supplier<ItemStack> icon, List<Supplier<? extends ItemLike>> items);

    <T extends Feature> Supplier<MapCodec<T>> registerFeatureType(String id, Supplier<MapCodec<T>> codec);

    <T extends MobEffect> Supplier<T> registerMobEffect(String id, Supplier<T> effect);

    <T extends Entity> Supplier<EntityType<T>> registerEntityType(String id, Supplier<EntityType<T>> type);

    Supplier<SoundEvent> registerSoundEvent(String id, Supplier<SoundEvent> sound);
}
