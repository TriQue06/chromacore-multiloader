package net.trique.strangerdepths.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.registry.ModItems;

public class ModItemTagsProvider extends ItemTagsProvider {

    // vanilla has these tags but no constants for them in ItemTags
    private static final TagKey<Item> SLABS = vanillaTag("slabs");
    private static final TagKey<Item> STAIRS = vanillaTag("stairs");
    private static final TagKey<Item> SMALL_FLOWERS = vanillaTag("small_flowers");
    private static final TagKey<Item> BEE_FOOD = vanillaTag("bee_food");
    private static final TagKey<Item> ORES = vanillaTag("ores");
    /** The ore tag that mods on both loaders share. */
    private static final TagKey<Item> COMMON_ORES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ores"));

    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        add(ItemTags.ARROWS, ModItems.GHOST_ARROW);
        add(SMALL_FLOWERS, ModItems.SCORCHING_POPPY);
        add(BEE_FOOD, ModItems.SCORCHING_POPPY);

        add(ORES, ModItems.PHOENIXTONE_ORE, ModItems.YASHARIUM_ORE);
        add(COMMON_ORES, ModItems.PHOENIXTONE_ORE, ModItems.YASHARIUM_ORE);

        // Unbreaking and Mending (and Curse of Vanishing)
        add(ItemTags.DURABILITY_ENCHANTABLE, ModItems.CELESTINE_WAND, ModItems.PHOENIX_WAND, ModItems.CELESTINE_HAMMER,
                ModItems.CELESTINE_SHIELD, ModItems.SHADOWSTEP_DAGGER, ModItems.GHOST_BOW);
        // Sharpness and its kind, Knockback, Looting and Fire Aspect
        add(ItemTags.MELEE_WEAPON_ENCHANTABLE, ModItems.CELESTINE_HAMMER, ModItems.SHADOWSTEP_DAGGER);
        // Power, Punch, Flame and Infinity
        add(ItemTags.BOW_ENCHANTABLE, ModItems.GHOST_BOW);

        add(STAIRS, ModItems.LEPIDOLITE_STAIRS, ModItems.POLISHED_LEPIDOLITE_STAIRS, ModItems.LEPIDOLITE_BRICK_STAIRS,
                ModItems.YASHARITE_STAIRS, ModItems.POLISHED_YASHARITE_STAIRS, ModItems.YASHARITE_BRICK_STAIRS,
                ModItems.SCORCHSTONE_STAIRS);
        add(SLABS, ModItems.LEPIDOLITE_SLAB, ModItems.POLISHED_LEPIDOLITE_SLAB, ModItems.LEPIDOLITE_BRICK_SLAB,
                ModItems.YASHARITE_SLAB, ModItems.POLISHED_YASHARITE_SLAB, ModItems.YASHARITE_BRICK_SLAB,
                ModItems.SCORCHSTONE_SLAB);
        add(ItemTags.WALLS, ModItems.LEPIDOLITE_WALL, ModItems.POLISHED_LEPIDOLITE_WALL, ModItems.LEPIDOLITE_BRICK_WALL,
                ModItems.YASHARITE_WALL, ModItems.POLISHED_YASHARITE_WALL, ModItems.YASHARITE_BRICK_WALL,
                ModItems.SCORCHSTONE_WALL);
    }

    @SafeVarargs
    private void add(TagKey<Item> tag, Supplier<Item>... items) {
        for (Supplier<Item> item : items) {
            tag(tag).add(item.get().builtInRegistryHolder().key());
        }
    }

    private static TagKey<Item> vanillaTag(String name) {
        return TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace(name));
    }
}
