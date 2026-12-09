package net.trique.chromacore.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.trique.chromacore.Constants;

public final class ModBlockTags {

    /**
     * What the Yashar Visor and the Yasharium Wand's reveal show through walls: ores, containers, valuables (Mythic
     * Upgrades' Spelunker list).
     */
    public static final TagKey<Block> YASHAR_VISOR_HIGHLIGHTED = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "yashar_visor_highlighted"));

    private ModBlockTags() {
    }
}
