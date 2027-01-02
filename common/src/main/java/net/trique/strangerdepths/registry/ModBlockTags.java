package net.trique.strangerdepths.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.trique.strangerdepths.Constants;

public final class ModBlockTags {

    /**
     * What the Yashar Visor shows through walls: ores, containers, valuables (Mythic
     * Upgrades' Spelunker list).
     */
    public static final TagKey<Block> YASHAR_VISOR_HIGHLIGHTED = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "yashar_visor_highlighted"));

    public static final TagKey<Block> YASHARIUM_SCAN_ORES = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "yasharium_scan_ores"));

    private ModBlockTags() {
    }
}
