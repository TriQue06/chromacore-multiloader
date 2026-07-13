package net.trique.chromacore.datagen;

import net.trique.chromacore.Constants;
import net.trique.chromacore.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ModItemTagsProvider extends ItemTagsProvider {

    private static final TagKey<Item> SLABS = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("slabs"));
    private static final TagKey<Item> STAIRS = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("stairs"));

    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {

        tag(STAIRS).addAll(keys(List.of(ModItems.LEPIDOLITE_STAIRS, ModItems.POLISHED_LEPIDOLITE_STAIRS, ModItems.LEPIDOLITE_BRICK_STAIRS)));
        tag(SLABS).addAll(keys(List.of(ModItems.LEPIDOLITE_SLAB, ModItems.POLISHED_LEPIDOLITE_SLAB, ModItems.LEPIDOLITE_BRICK_SLAB)));
        tag(ItemTags.WALLS).addAll(keys(List.of(ModItems.LEPIDOLITE_WALL, ModItems.POLISHED_LEPIDOLITE_WALL, ModItems.LEPIDOLITE_BRICK_WALL)));
    }

    private static List<ResourceKey<Item>> keys(List<Supplier<Item>> items) {
        return items.stream().map(item -> item.get().builtInRegistryHolder().key()).collect(Collectors.toList());
    }
}
