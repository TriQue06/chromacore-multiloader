package net.trique.strangerdepths.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.trique.strangerdepths.registry.ModBlocks;

/** Scorching vines hanging from cave ceilings, see {@link RoofVinesFeature}. */
public class ScorchingVinesFeature extends RoofVinesFeature {

    public static final MapCodec<ScorchingVinesFeature> CODEC = MapCodec.unit(ScorchingVinesFeature::new);

    @Override
    public MapCodec<ScorchingVinesFeature> codec() {
        return CODEC;
    }

    @Override
    protected Block headBlock() {
        return ModBlocks.SCORCHING_VINES.get();
    }

    @Override
    protected Block bodyBlock() {
        return ModBlocks.SCORCHING_VINES_PLANT.get();
    }

    /** Half the gleaming vines' average length. */
    @Override
    protected float lengthScale() {
        return 0.5F;
    }
}
