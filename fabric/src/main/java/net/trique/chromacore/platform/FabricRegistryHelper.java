package net.trique.chromacore.platform;

import com.mojang.serialization.MapCodec;
import net.trique.chromacore.Constants;
import net.trique.chromacore.platform.services.IRegistryHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.List;
import java.util.function.Supplier;

public class FabricRegistryHelper implements IRegistryHelper {

    @Override
    public <T extends Block> Supplier<T> registerBlock(String id, Supplier<T> block) {
        T value = Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), block.get());
        return () -> value;
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String id, Supplier<T> item) {
        T value = Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), item.get());
        return () -> value;
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String id, Component title, Supplier<ItemStack> icon, List<Supplier<? extends ItemLike>> items) {
        CreativeModeTab tab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(title)
                .icon(icon)
                .displayItems((parameters, output) -> {
                    for (Supplier<? extends ItemLike> item : items) {
                        output.accept(item.get());
                    }
                })
                .build();
        CreativeModeTab value = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), tab);
        return () -> value;
    }

    @Override
    public <T extends Feature> Supplier<MapCodec<T>> registerFeatureType(String id, Supplier<MapCodec<T>> codec) {
        MapCodec<T> value = Registry.register(BuiltInRegistries.FEATURE_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), codec.get());
        return () -> value;
    }

    @Override
    public <T extends MobEffect> Supplier<T> registerMobEffect(String id, Supplier<T> effect) {
        T value = Registry.register(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), effect.get());
        return () -> value;
    }

    @Override
    public <T extends ParticleType<?>> Supplier<T> registerParticleType(String id, Supplier<T> type) {
        T value = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), type.get());
        return () -> value;
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntityType(String id, Supplier<EntityType<T>> type) {
        EntityType<T> value = Registry.register(BuiltInRegistries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), type.get());
        return () -> value;
    }

    @Override
    public Supplier<SoundEvent> registerSoundEvent(String id, Supplier<SoundEvent> sound) {
        SoundEvent value = Registry.register(BuiltInRegistries.SOUND_EVENT, Identifier.fromNamespaceAndPath(Constants.MOD_ID, id), sound.get());
        return () -> value;
    }
}
