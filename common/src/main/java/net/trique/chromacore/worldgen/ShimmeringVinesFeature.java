package net.trique.chromacore.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.trique.chromacore.registry.ModBlocks;

/** Shimmering vines hanging from cave ceilings, see {@link RoofVinesFeature}. */
public class ShimmeringVinesFeature extends RoofVinesFeature {

    public static final MapCodec<ShimmeringVinesFeature> CODEC = MapCodec.unit(ShimmeringVinesFeature::new);

    @Override
    public MapCodec<ShimmeringVinesFeature> codec() {
        return CODEC;
    }

    @Override
    protected Block headBlock() {
        return ModBlocks.SHIMMERING_VINES.get();
    }

    @Override
    protected Block bodyBlock() {
        return ModBlocks.SHIMMERING_VINES_PLANT.get();
    }
}
