package net.trique.chromacore.platform.services;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.List;
import java.util.function.Supplier;

public interface IRegistryHelper {

    <T extends Block> Supplier<T> registerBlock(String id, Supplier<T> block);

    <T extends Item> Supplier<T> registerItem(String id, Supplier<T> item);

    Supplier<CreativeModeTab> registerCreativeTab(String id, Component title, Supplier<ItemStack> icon, List<Supplier<? extends ItemLike>> items);

    <T extends Feature<?>> Supplier<T> registerFeature(String id, Supplier<T> feature);

    <T extends MobEffect> Supplier<T> registerMobEffect(String id, Supplier<T> effect);

    <T extends ParticleType<?>> Supplier<T> registerParticleType(String id, Supplier<T> type);

    <T extends Entity> Supplier<EntityType<T>> registerEntityType(String id, Supplier<EntityType<T>> type);
}
