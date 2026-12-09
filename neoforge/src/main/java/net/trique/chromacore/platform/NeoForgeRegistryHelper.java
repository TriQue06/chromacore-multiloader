package net.trique.chromacore.platform;

import com.mojang.serialization.MapCodec;
import net.trique.chromacore.Constants;
import net.trique.chromacore.platform.services.IRegistryHelper;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public class NeoForgeRegistryHelper implements IRegistryHelper {

    @Override
    public Item createShimmerCapsule(Item.Properties properties) {
        return new net.trique.chromacore.item.ShimmerAccessoryItem(properties);
    }

    @Override
    public Item createYasharVisor(Item.Properties properties) {
        return new net.trique.chromacore.item.YasharVisorItem(properties);
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Constants.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES = DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID);
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Constants.MOD_ID);
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, Constants.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Constants.MOD_ID);
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, Constants.MOD_ID);

    @Override
    public <T extends Block> Supplier<T> registerBlock(String id, Supplier<T> block) {
        return BLOCKS.register(id, block);
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String id, Supplier<T> item) {
        return ITEMS.register(id, item);
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String id, Component title, Supplier<ItemStack> icon, List<Supplier<? extends ItemLike>> items) {
        return CREATIVE_MODE_TABS.register(id, () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(title)
                .icon(icon)
                .displayItems((parameters, output) -> {
                    for (Supplier<? extends ItemLike> item : items) {
                        output.accept(item.get());
                    }
                })
                .build());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Feature> Supplier<MapCodec<T>> registerFeatureType(String id, Supplier<MapCodec<T>> codec) {
        return (Supplier<MapCodec<T>>) (Supplier<?>) FEATURE_TYPES.register(id, codec);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends MobEffect> Supplier<T> registerMobEffect(String id, Supplier<T> effect) {
        return (Supplier<T>) MOB_EFFECTS.register(id, effect);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ParticleType<?>> Supplier<T> registerParticleType(String id, Supplier<T> type) {
        return (Supplier<T>) PARTICLE_TYPES.register(id, type);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Entity> Supplier<EntityType<T>> registerEntityType(String id, Supplier<EntityType<T>> type) {
        return (Supplier<EntityType<T>>) (Supplier<?>) ENTITY_TYPES.register(id, type);
    }

    @Override
    public Supplier<SoundEvent> registerSoundEvent(String id, Supplier<SoundEvent> sound) {
        return SOUND_EVENTS.register(id, sound);
    }
}
