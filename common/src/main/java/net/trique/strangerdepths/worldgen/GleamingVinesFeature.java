package net.trique.strangerdepths.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.trique.strangerdepths.registry.ModBlocks;

/** Gleaming vines hanging from cave ceilings, see {@link RoofVinesFeature}. */
public class GleamingVinesFeature extends RoofVinesFeature {

    public static final MapCodec<GleamingVinesFeature> CODEC = MapCodec.unit(GleamingVinesFeature::new);

    @Override
    public MapCodec<GleamingVinesFeature> codec() {
        return CODEC;
    }

    @Override
    protected Block headBlock() {
        return ModBlocks.GLEAMING_VINES.get();
    }

    @Override
    protected Block bodyBlock() {
        return ModBlocks.GLEAMING_VINES_PLANT.get();
    }
}
